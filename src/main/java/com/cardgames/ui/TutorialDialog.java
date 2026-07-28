package com.cardgames.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.TextFlow;
import javafx.scene.text.Text;

/** Shows a "How to Play" popup with the rules of a given game. */
public final class TutorialDialog {

    private TutorialDialog() {
    }

    public static void show(String gameTitle, String rulesText) {
        Alert alert = new Alert(Alert.AlertType.NONE, "", ButtonType.OK);
        alert.setTitle("How to Play: " + gameTitle);
        alert.setHeaderText(gameTitle + " — Tutorial");

        Text text = new Text(rulesText);
        text.setWrappingWidth(440);
        TextFlow flow = new TextFlow(text);
        flow.setStyle("-fx-padding: 8;");

        ScrollPane scrollPane = new ScrollPane(flow);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefSize(480, 380);

        alert.getDialogPane().setContent(scrollPane);
        alert.getDialogPane().getStylesheets().add(
                TutorialDialog.class.getResource("/com/cardgames/styles.css").toExternalForm());
        alert.showAndWait();
    }
}
