package com.alexandria.controller;

import com.alexandria.model.Text;
import com.alexandria.model.Quotation;
import com.alexandria.model.User;
import com.alexandria.service.analysis.SearchMatch;
import com.alexandria.service.analysis.SearchServiceINT;
import com.alexandria.service.analysis.SearchSettings;
import com.alexandria.service.analysis.TermAnalysisResult;
import com.alexandria.service.analysis.TermAnalysisServiceINT;
import com.alexandria.service.analysis.TextAnalysisResult;
import com.alexandria.service.analysis.TextAnalysisServiceINT;
import com.alexandria.view.screens.AnalyseScreen;
import com.alexandria.service.ArchiveTermAnalysisService;
import com.alexandria.service.ArchiveTextAnalysisService;
import com.alexandria.service.LocalizationService;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.io.File;
import java.util.List;

public class AnalyseController {

    private final SearchServiceINT searchService;
    private final TermAnalysisServiceINT termAnalysisService;
    private final TextAnalysisServiceINT textAnalysisService;
    private final QuotationController quotationController;
    private final UserSessionController session = UserSessionController.getInstance();
    private final ArchiveTextAnalysisService archiveTextAnalysisService = new ArchiveTextAnalysisService();
    private final ArchiveTermAnalysisService archiveTermAnalysisService = new ArchiveTermAnalysisService();
    private final Map<String, TermAnalysisResult> trackedTerms = new LinkedHashMap<>();
    private final Set<String> savedTerms = new HashSet<>();

    private TextAnalysisResult currentTextAnalysis;
    private boolean textAnalysisSaved;
    private Text currentText;
    private List<Integer> currentPageOffsets = List.of();
    private List<SearchMatch> currentSearchMatches = List.of();
    private int currentSearchMatchIndex = -1;

    public AnalyseController(
            SearchServiceINT searchService,
            TermAnalysisServiceINT termAnalysisService,
            TextAnalysisServiceINT textAnalysisService) {

        this.searchService = searchService;
        this.termAnalysisService = termAnalysisService;
        this.textAnalysisService = textAnalysisService;
        this.quotationController = new QuotationController();
    }

    public TextAnalysisOutcome openText(Text text, List<Integer> pageOffsets) {
        if (text == null)
            return TextAnalysisOutcome.error(LocalizationService.getInstance().get("sm.noTextSupplied"));

        currentText = text;
        currentPageOffsets = pageOffsets == null ? List.of() : List.copyOf(pageOffsets);

        try {
            User user = session.getCurrentUser();
            Integer userId = user == null ? null : user.getId();
            Integer textId = text.getId();

            if (!java.util.Objects.equals(userId, text.getUserId())) {
                userId = null;
                textId = null;
            }

            quotationController.openText(userId, textId);
            clearSearchState();
            textAnalysisSaved = false;
            trackedTerms.clear();
            savedTerms.clear();
            return TextAnalysisOutcome.ok(computeTextAnalysis());
        } catch (Exception e) {
            return TextAnalysisOutcome.error(
                    LocalizationService.getInstance().get("sm.couldNotProcessTextAnalysis") + " " + e.getMessage());
        }
    }

    public void configureScreen(
            AnalyseScreen analyseScreen,
            Text text,
            List<Integer> pageOffsets,
            File sourceFile) {

        TextAnalysisOutcome outcome = openText(
                text,
                pageOffsets);

        analyseScreen.loadDocument(
                text.getTitle(),
                text.getFileName(),
                text.getContent(),
                text.getFileType(),
                sourceFile == null
                        ? null
                        : sourceFile.toPath(),
                pageOffsets);

        analyseScreen.setQuotations(
                quotationController.getQuotations());

        if (!outcome.success()) {
            System.err.println(outcome.message());
            return;
        }

        TextAnalysisResult analysis = outcome.result();

        analyseScreen.setTextAnalysis(
                analysis.frequentWords(),
                analysis.importantFragments());

        configureTermDetail(analyseScreen);
        configureQuotations(analyseScreen);
        configureSearch(analyseScreen);
    }

    public SearchOutcome search(String term) {
        return search(term, SearchSettings.defaults());
    }

    public void untrackTerm(String term) {
        trackedTerms.remove(term);
        savedTerms.remove(term);
    }

    public record SaveOutcome(boolean success, String message, int savedCount) {

        static SaveOutcome ok(int savedCount) {
            return new SaveOutcome(true, null, savedCount);
        }

        static SaveOutcome error(String message) {
            return new SaveOutcome(false, message, 0);
        }
    }

    public SaveOutcome saveAnalysis() {
        if (currentText == null) {
            return SaveOutcome.error(LocalizationService.getInstance().get("sm.noTextOpen"));
        }

        User user = session.getCurrentUser();
        if (user == null
                || currentText.getId() == null
                || !java.util.Objects.equals(user.getId(), currentText.getUserId())) {
            return SaveOutcome.error(LocalizationService.getInstance().get("sm.logInAndSaveProject"));
        }

        int saved = 0;

        try {
            if (currentTextAnalysis != null && !textAnalysisSaved) {
                archiveTextAnalysisService.save(currentText, currentTextAnalysis);
                textAnalysisSaved = true;
                saved++;
            }

            for (Map.Entry<String, TermAnalysisResult> entry : trackedTerms.entrySet()) {
                if (savedTerms.contains(entry.getKey())) {
                    continue;
                }
                archiveTermAnalysisService.save(currentText, entry.getValue());
                savedTerms.add(entry.getKey());
                saved++;
            }
        } catch (SQLException | RuntimeException e) {
            return SaveOutcome.error(LocalizationService.getInstance().get("sm.couldNotSaveAnalysis") + " " + e.getMessage());
        }

        return SaveOutcome.ok(saved);
    }

    public SearchOutcome search(
            String term,
            boolean caseSensitive,
            boolean fuzzy,
            boolean wholeWordsOnly) {
        return search(term, caseSensitive, fuzzy, wholeWordsOnly, false);
    }

    public SearchOutcome search(String term, SearchSettings settings) {
        if (settings == null) {
            settings = SearchSettings.defaults();
        }
        SearchOutcome outcome = search(
                term,
                settings.caseSensitive(),
                settings.fuzzy(),
                settings.wholeWordsOnly(),
                settings.ignoreStopWords());

        if (outcome.success()) {
            currentSearchMatches = outcome.matches();
            if (currentSearchMatches.isEmpty()) {
                currentSearchMatchIndex = -1;
            } else {
                currentSearchMatchIndex = 0;
                trackedTerms.put(term, outcome.termAnalysis());
            }
        } else {
            clearSearchState();
        }

        return outcome;
    }

    public SearchOutcome search(
            String term,
            boolean caseSensitive,
            boolean fuzzy,
            boolean wholeWordsOnly,
            boolean ignoreStopWords) {

        if (currentText == null) {
            return SearchOutcome.error(LocalizationService.getInstance().get("sm.noTextOpen"));
        }

        if (term == null || term.isBlank()) {
            return SearchOutcome.error(LocalizationService.getInstance().get("sm.searchTermEmpty"));
        }

        try {
            SearchSettings settings = new SearchSettings(caseSensitive, fuzzy, wholeWordsOnly, ignoreStopWords);

            List<SearchMatch> matches = searchService.search(
                    currentText.getContent(),
                    term,
                    settings,
                    currentPageOffsets);

            TermAnalysisResult termResult = computeTermAnalysis(term);

            return SearchOutcome.ok(matches, termResult);

        } catch (RuntimeException e) {
            return SearchOutcome.error(
                    LocalizationService.getInstance().get("sm.couldNotCompleteSearch") + " " + e.getMessage());
        }
    }

    public SearchMatch nextMatch() {
        if (currentSearchMatches.isEmpty()) {
            return null;
        }

        currentSearchMatchIndex = (currentSearchMatchIndex + 1)
                % currentSearchMatches.size();
        return currentSearchMatches.get(currentSearchMatchIndex);
    }

    public SearchMatch previousMatch() {
        if (currentSearchMatches.isEmpty()) {
            return null;
        }

        currentSearchMatchIndex = (currentSearchMatchIndex - 1
                + currentSearchMatches.size()) % currentSearchMatches.size();
        return currentSearchMatches.get(currentSearchMatchIndex);
    }

    private void clearSearchState() {
        currentSearchMatches = List.of();
        currentSearchMatchIndex = -1;
    }

    private TextAnalysisResult computeTextAnalysis() {
        TextAnalysisResult result = textAnalysisService.analyzeText(currentText.getContent(), currentPageOffsets);
        currentTextAnalysis = result;
        return result;
    }

    private TermAnalysisResult computeTermAnalysis(String term) {
        TermAnalysisResult result = termAnalysisService.analyzeTerm(
                currentText.getContent(),
                term);

        // TODO: Persist term analysis/statistics in the db.
        // Currently analysis is calculated in memory only.
        // IMPORTANT: do not remove in memory it is used for guests

        return result;
    }

    private void configureTermDetail(AnalyseScreen analyseScreen) {
        analyseScreen.setOnTermDetailRequested(word -> {
            SearchOutcome outcome = search(word, analyseScreen.getSearchSettings());

            if (!outcome.success()) {
                System.err.println(outcome.message());
                return;
            }

            analyseScreen.showTermDetail(
                    word,
                    outcome.termAnalysis(),
                    outcome.matches());
        });
    }

    private void configureQuotations(
            AnalyseScreen analyseScreen) {

        analyseScreen.setOnQuotationRequested(
                (quotationText, location) -> {

                    Quotation quotation;

                    try {
                        quotation = quotationController.addQuotation(
                                quotationText,
                                location);
                    } catch (Exception e) {
                        System.err.println("Could not save quotation: " + e.getMessage());
                        return null;
                    }

                    if (quotation == null) {
                        return null;
                    }

                    analyseScreen.setQuotations(
                            quotationController.getQuotations());

                    return quotation.getId();
                });

        analyseScreen.setOnQuotationDeleteRequested(
                quotation -> {

                    if (quotation == null
                            || quotation.getId() == null) {
                        return;
                    }

                    int quotationId = quotation.getId();

                    boolean removed;

                    try {
                        removed = quotationController.removeQuotation(quotationId);
                    } catch (Exception e) {
                        System.err.println("Could not delete quotation: " + e.getMessage());
                        return;
                    }

                    if (!removed) {
                        return;
                    }

                    analyseScreen.removeQuotationHighlight(
                            quotationId);

                    analyseScreen.setQuotations(
                            quotationController.getQuotations());
                });

        analyseScreen.setOnQuotationEditRequested(
                quotation -> {
                    if (quotation == null || quotation.getId() == null) {
                        return;
                    }

                    try {
                        boolean updated = quotationController.updateQuotation(quotation);

                        if (!updated) {
                            quotationController.reloadQuotations();
                        }
                    } catch (Exception e) {
                        System.err.println("Could not update quotation: " + e.getMessage());

                        try {
                            quotationController.reloadQuotations();
                        } catch (Exception reloadError) {
                            System.err.println("Could not reload quotations: " + reloadError.getMessage());
                        }
                    }

                    analyseScreen.setQuotations(quotationController.getQuotations());
                });
    }

    private void configureSearch(AnalyseScreen analyseScreen) {
        analyseScreen.setOnSearch(term -> {
            SearchOutcome outcome = search(term, analyseScreen.getSearchSettings());

            if (!outcome.success()) {
                System.err.println(outcome.message());
                return;
            }

            analyseScreen.showSearchResults(
                    term,
                    outcome.matches(),
                    outcome.termAnalysis());
        });

        analyseScreen.setOnPreviousMatch(() -> {
            if (previousMatch() != null) {
                analyseScreen.showSearchMatch(
                        currentSearchMatches,
                        currentSearchMatchIndex);
            }
        });

        analyseScreen.setOnNextMatch(() -> {
            if (nextMatch() != null) {
                analyseScreen.showSearchMatch(
                        currentSearchMatches,
                        currentSearchMatchIndex);
            }
        });

        analyseScreen.setOnTrackedTermRemoved(this::untrackTerm);
    }

    public record TextAnalysisOutcome(
            boolean success,
            String message,
            TextAnalysisResult result) {

        static TextAnalysisOutcome ok(TextAnalysisResult result) {
            return new TextAnalysisOutcome(true, null, result);
        }

        static TextAnalysisOutcome error(String message) {
            return new TextAnalysisOutcome(false, message, null);
        }
    }

    public record SearchOutcome(
            boolean success,
            String message,
            List<SearchMatch> matches,
            TermAnalysisResult termAnalysis) {

        static SearchOutcome ok(
                List<SearchMatch> matches,
                TermAnalysisResult termAnalysis) {

            return new SearchOutcome(true, null, matches, termAnalysis);
        }

        static SearchOutcome error(String message) {
            return new SearchOutcome(false, message, List.of(), null);
        }
    }
}
