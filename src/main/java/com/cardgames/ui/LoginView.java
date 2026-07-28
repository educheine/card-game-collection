package com.cardgames.ui;

import com.cardgames.db.PlayerDAO;
import com.cardgames.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

import java.util.List;

/** First screen shown on launch: pick an existing player profile or create a new one. */
public class LoginView {

    public static void show() {
        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.getStyleClass().add("login-root");

        Label title = new Label("Card Game Collection");
        title.getStyleClass().add("title-label");

        Label subtitle = new Label("Blackjack • War • Tarot Fortune");
        subtitle.getStyleClass().add("subtitle-label");

        PlayerDAO playerDAO = new PlayerDAO();
        List<String> existingNames = playerDAO.listPlayerNames();

        ListView<String> playerList = new ListView<>();
        playerList.getItems().addAll(existingNames);
        playerList.setPrefHeight(160);
        playerList.setPrefWidth(280);

        Button continueButton = new Button("Continue with Selected Player");
        continueButton.setDisable(true);
        Button deleteButton = new Button("Delete Selected Player");
        deleteButton.setDisable(true);
        playerList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            continueButton.setDisable(newV == null);
            deleteButton.setDisable(newV == null);
        });

        continueButton.setOnAction(e -> {
            String selected = playerList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                loadAndEnter(playerDAO, selected);
            }
        });

        deleteButton.setOnAction(e -> {
            String selected = playerList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete player \"" + selected + "\"? This permanently removes their balance "
                            + "and game history. This cannot be undone.",
                    ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Delete Player");
            confirm.setHeaderText(null);
            Optional<ButtonType> choice = confirm.showAndWait();
            if (choice.isPresent() && choice.get() == ButtonType.YES) {
                playerDAO.deletePlayerByName(selected);
                playerList.getItems().remove(selected);
                playerList.getSelectionModel().clearSelection();
            }
        });

        Label orLabel = new Label("— or create a new player —");
        orLabel.getStyleClass().add("subtitle-label");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter a new player name");
        nameField.setMaxWidth(280);

        Button createButton = new Button("Create Player & Start");
        createButton.getStyleClass().add("primary-button");
        createButton.setOnAction(e -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if (name.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter a name for your new player.").showAndWait();
                return;
            }
            if (playerDAO.findByName(name).isPresent()) {
                new Alert(Alert.AlertType.WARNING, "That name is already taken. Pick a different one.").showAndWait();
                return;
            }
            Player player = playerDAO.createPlayer(name);
            PlayerSession.setCurrentPlayer(player);
            MainMenuView.show();
        });

        HBox playerActions = new HBox(10, continueButton, deleteButton);
        playerActions.setAlignment(Pos.CENTER);

        VBox card = new VBox(14, title, subtitle, new Label(" "), playerList, playerActions,
                orLabel, nameField, createButton);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("card-panel");
        card.setMaxWidth(400);

        root.getChildren().add(card);

        SceneManager.setRoot(root);
    }

    private static void loadAndEnter(PlayerDAO playerDAO, String name) {
        playerDAO.findByName(name).ifPresent(player -> {
            PlayerSession.setCurrentPlayer(player);
            MainMenuView.show();
        });
    }
}
