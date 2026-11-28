package com.alexandria.view.components.shared.search;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import com.alexandria.service.LocalizationService;
import com.alexandria.service.analysis.SearchSettings;
import com.alexandria.view.components.shared.SearchInput;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SearchView extends VBox {

    private final SearchInput searchInput;
    private final Button previousButton;
    private final Button nextButton;
    private final TrackedWordsList trackedWordsList;

    private final CheckBox fuzzyCheckBox = new CheckBox();
    private final CheckBox caseCheckBox = new CheckBox();
    private final CheckBox wholeWordCheckBox = new CheckBox();
    private final CheckBox stopWordsCheckBox = new CheckBox();
    private final Label noMatchesLabel = new Label();

    private String promptKey = "analyse.searchTermFrequency";

    private SearchCallback onSearch;
    private Runnable onPreviousMatch;
    private Runnable onNextMatch;

    public SearchView() {
        getStyleClass().add("search-view");

        searchInput = new SearchInput("");

        previousButton = createIconButton(FontAwesomeSolid.CHEVRON_UP);
        nextButton = createIconButton(FontAwesomeSolid.CHEVRON_DOWN);

        trackedWordsList = new TrackedWordsList();

        HBox navigationButtons = new HBox(
                previousButton,
                nextButton);

        navigationButtons.setAlignment(Pos.CENTER_RIGHT);
        navigationButtons.getStyleClass().add("search-navigation-buttons");

        HBox searchControls = new HBox(
                searchInput,
                navigationButtons);

        searchControls.setAlignment(Pos.CENTER_LEFT);
        searchControls.setPadding(new Insets(4, 0, 4, 0));

        HBox.setHgrow(searchInput, Priority.ALWAYS);

        FlowPane searchOptions = new FlowPane(
                8,
                4,
                fuzzyCheckBox,
                caseCheckBox,
                wholeWordCheckBox,
                stopWordsCheckBox);

        noMatchesLabel.getStyleClass().add("text-muted");
        setNoMatchesVisible(false);

        getChildren().addAll(
                searchControls,
                noMatchesLabel,
                searchOptions,
                trackedWordsList);

        wireEvents();
        refreshText();
        LocalizationService.getInstance().addListener(locale -> refreshText());
    }

    public void setPromptKey(String promptKey) {
        this.promptKey = promptKey;
        refreshText();
    }

    public void refreshText() {
        LocalizationService i18n = LocalizationService.getInstance();
        searchInput.setPromptText(i18n.get(promptKey));
        fuzzyCheckBox.setText(i18n.get("analyse.fuzzy"));
        caseCheckBox.setText(i18n.get("analyse.caseSensitive"));
        wholeWordCheckBox.setText(i18n.get("analyse.wholeWord"));
        stopWordsCheckBox.setText(i18n.get("analyse.stopWords"));
        noMatchesLabel.setText(i18n.get("analyse.noMatches"));
        trackedWordsList.refreshText();
    }

    private void wireEvents() {
        searchInput.textProperty().addListener((observable, oldText, newText) -> setNoMatchesVisible(false));

        searchInput.setOnSearch(term -> {
            if (onSearch != null) {
                onSearch.onSearch(term);
            }
        });

        previousButton.setOnAction(event -> {
            if (onPreviousMatch != null) {
                onPreviousMatch.run();
            }
        });

        nextButton.setOnAction(event -> {
            if (onNextMatch != null) {
                onNextMatch.run();
            }
        });

        // Fuzzy and whole word together doesn't make sense. Checking one unchecks the other
        fuzzyCheckBox.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                wholeWordCheckBox.setSelected(false);
            }
        });
        wholeWordCheckBox.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                fuzzyCheckBox.setSelected(false);
            }
        });

        CheckBox[] options = {
                fuzzyCheckBox,
                caseCheckBox,
                wholeWordCheckBox,
                stopWordsCheckBox
        };

        for (CheckBox option : options) {
            option.getStyleClass().add("text-muted");
            option.setOnAction(e -> {
                String term = searchInput.getText();
                if (onSearch != null && term != null && !term.isBlank()) {
                    onSearch.onSearch(term);
                }
            });
        }
    }

    public SearchSettings getSearchSettings() {
        return new SearchSettings(
                caseCheckBox.isSelected(),
                fuzzyCheckBox.isSelected(),
                wholeWordCheckBox.isSelected(),
                stopWordsCheckBox.isSelected());
    }

    private Button createIconButton(FontAwesomeSolid icon) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.getStyleClass().add("text-muted");

        Button button = new Button();
        button.setGraphic(fontIcon);

        button.getStyleClass().add("icon-button");
        button.getStyleClass().add("search-navigation-button");

        return button;
    }

    public void setOnSearch(SearchCallback callback) {
        this.onSearch = callback;
    }

    public void setOnPreviousMatch(Runnable callback) {
        this.onPreviousMatch = callback;
    }

    public void setOnNextMatch(Runnable callback) {
        this.onNextMatch = callback;
    }

    public String getSearchText() {
        return searchInput.getText();
    }

    public SearchInput getSearchInput() {
        return searchInput;
    }

    public TrackedWordsList getTrackedWordsList() {
        return trackedWordsList;
    }

    public void setNoMatchesVisible(boolean isVisible) {
        noMatchesLabel.setVisible(isVisible);
        noMatchesLabel.setManaged(isVisible);
    }

    public void reset() {
        searchInput.textProperty().set("");
        trackedWordsList.reset();
    }

    @FunctionalInterface
    public interface SearchCallback {
        void onSearch(String term);
    }
}
