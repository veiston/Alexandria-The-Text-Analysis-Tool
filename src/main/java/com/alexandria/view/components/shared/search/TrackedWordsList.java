package com.alexandria.view.components.shared.search;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import com.alexandria.service.LocalizationService;
import com.alexandria.view.components.shared.FrequencyBar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class TrackedWordsList extends VBox {
    private final Label headingLabel = new Label();
    private final Label countBadge = new Label("0");
    private final FontIcon toggleIcon = new FontIcon(FontAwesomeSolid.CHEVRON_UP);
    private final Button toggleButton = new Button();

    private final VBox rowsHost = new VBox(8);
    private final Label emptyLabel = new Label();

    private final Map<String, Row> rows = new LinkedHashMap<>();
    private final Map<String, VBox> groups = new LinkedHashMap<>();

    private boolean expanded = true;
    private String activeTerm;

    private Consumer<String> onInfo = word -> {
    };
    private Consumer<String> onRemove = word -> {
    };
    private Consumer<String> onGoTo = word -> {
    };

    public TrackedWordsList() {
        getStyleClass().add("tracked-words-panel");
        setSpacing(8);
        setPadding(new Insets(8, 0, 0, 0));

        headingLabel.getStyleClass().add("heading-md");
        countBadge.getStyleClass().add("text-muted");

        toggleIcon.getStyleClass().add("text-muted");
        toggleButton.setGraphic(toggleIcon);
        toggleButton.getStyleClass().add("icon-button");
        toggleButton.setOnAction(e -> setExpanded(!expanded));

        HBox headerLeft = new HBox(8, headingLabel, countBadge);
        headerLeft.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(headerLeft, Priority.ALWAYS);

        HBox header = new HBox(headerLeft, toggleButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("tracked-words-header");

        emptyLabel.getStyleClass().add("text-muted");

        getChildren().addAll(header, rowsHost);

        refreshText();
        LocalizationService.getInstance().addListener(locale -> refreshText());
        showEmptyIfNeeded();
    }

    public void refreshText() {
        LocalizationService i18n = LocalizationService.getInstance();
        headingLabel.setText(i18n.get("analyse.trackedWords"));
        emptyLabel.setText(i18n.get("analyse.searchTermToTrack"));
    }

    public void addOrUpdate(String word, int count) {
        addOrUpdateInGroup(null, word, word, count);
    }

    public void addOrUpdateInGroup(String group, String label, String key, int count) {
        if (key == null || key.isBlank()) {
            return;
        }

        Row row = rows.get(key);

        if (row == null) {
            row = new Row(key, label, group);
            rows.put(key, row);
            hostFor(group).getChildren().add(row.container);
        }

        row.count = Math.max(0, count);

        refreshBars();
        showEmptyIfNeeded();
    }

    public boolean contains(String key) {
        return rows.containsKey(key);
    }

    public void remove(String word) {
        Row row = rows.remove(word);

        if (row == null) {
            return;
        }

        hostFor(row.group).getChildren().remove(row.container);
        removeGroupIfEmpty(row.group);

        if (word.equals(activeTerm)) {
            activeTerm = null;
        }

        refreshBars();
        showEmptyIfNeeded();
    }

    public void setActiveTerm(String word) {
        activeTerm = word;
    }

    public void setOnInfo(Consumer<String> handler) {
        onInfo = handler == null ? word -> {
        } : handler;
    }

    public void setOnRemove(Consumer<String> handler) {
        onRemove = handler == null ? word -> {
        } : handler;
    }

    public void setOnGoTo(Consumer<String> handler) {
        onGoTo = handler == null ? word -> {
        } : handler;
    }

    public void reset() {
        rows.clear();
        groups.clear();
        rowsHost.getChildren().clear();
        activeTerm = null;
        showEmptyIfNeeded();
    }

    private VBox hostFor(String group) {
        if (group == null) {
            return rowsHost;
        }

        return groups.computeIfAbsent(group, this::createGroup);
    }

    /* Group A/B together under one headline */
    private VBox createGroup(String group) {
        Label heading = new Label(group);
        heading.getStyleClass().add("term-frequency-label");
        heading.setWrapText(true);

        VBox groupBox = new VBox(heading);
        rowsHost.getChildren().add(groupBox);
        return groupBox;
    }

    private void removeGroupIfEmpty(String group) {
        if (group == null) {
            return;
        }

        boolean hasRows = rows.values().stream().anyMatch(row -> group.equals(row.group));

        if (!hasRows) {
            rowsHost.getChildren().remove(groups.remove(group));
        }
    }

    private void setExpanded(boolean value) {
        expanded = value;

        rowsHost.setManaged(expanded);
        rowsHost.setVisible(expanded);

        toggleIcon.setIconCode(expanded
                ? FontAwesomeSolid.CHEVRON_UP
                : FontAwesomeSolid.CHEVRON_DOWN);
    }

    private void showEmptyIfNeeded() {
        countBadge.setText(String.valueOf(rows.size()));

        boolean isEmpty = rows.isEmpty();

        if (isEmpty && !rowsHost.getChildren().contains(emptyLabel)) {
            rowsHost.getChildren().setAll(emptyLabel);
        } else if (!isEmpty) {
            rowsHost.getChildren().remove(emptyLabel);
        }
    }

    private void refreshBars() {
        int maxCount = rows.values().stream()
                .mapToInt(row -> row.count)
                .max()
                .orElse(1);

        for (Row row : rows.values()) {
            row.updateBar(maxCount);
        }
    }

    private final class Row {
        private final HBox container;
        private final FrequencyBar frequencyBar;
        private final Label countLabel;
        private final String group;

        private int count;

        private Row(String word, String label, String group) {
            this.group = group;

            Label termLabel = new Label(label);
            termLabel.getStyleClass().add("term-frequency-label");
            termLabel.setWrapText(true);

            frequencyBar = new FrequencyBar();

            HBox.setHgrow(frequencyBar, Priority.ALWAYS);

            countLabel = new Label("0");
            countLabel.getStyleClass().add("text-muted");
            countLabel.setMinWidth(28);

            Button goToButton = createIconButton(FontAwesomeSolid.LOCATION_ARROW, "tracked-word-goto");
            goToButton.setOnAction(e -> onGoTo.accept(word));

            Button removeButton = createIconButton(FontAwesomeSolid.TRASH, "tracked-word-remove");
            removeButton.setOnAction(e -> onRemove.accept(word));

            HBox barLine = new HBox(10, frequencyBar, countLabel);
            barLine.setAlignment(Pos.CENTER_LEFT);

            Region clickableArea;
            if (group == null) {
                // Term gets its own line so long query has space to wrap instead of truncating
                clickableArea = new VBox(4, termLabel, barLine);
            } else {
                barLine.getChildren().add(0, termLabel);
                clickableArea = barLine;
            }
            clickableArea.setMinWidth(0);
            HBox.setHgrow(clickableArea, Priority.ALWAYS);
            clickableArea.setOnMouseClicked(e -> onInfo.accept(word));

            container = new HBox(8, clickableArea, goToButton, removeButton);
            container.setAlignment(Pos.CENTER_LEFT);
            container.getStyleClass().add("tracked-word-row");
        }

        private void updateBar(int maxCount) {
            countLabel.setText(String.valueOf(count));

            double ratio = maxCount <= 0 ? 0 : (double) count / maxCount;
            frequencyBar.setRatio(ratio);
        }

        private Button createIconButton(FontAwesomeSolid icon, String styleClass) {
            FontIcon fontIcon = new FontIcon(icon);
            fontIcon.getStyleClass().add("text-muted");

            Button button = new Button();
            button.setGraphic(fontIcon);
            button.getStyleClass().addAll("icon-button", styleClass);

            return button;
        }
    }
}
