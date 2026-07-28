package com.cardgames.ui;

import com.cardgames.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Reusable header shown at the top of every screen: player name, live balance, and a Main Menu button. */
public class TopBar extends HBox {

    private final Label balanceLabel = new Label();

    public TopBar(Player player, Runnable onMainMenu) {
        setPadding(new Insets(12, 20, 12, 20));
        setSpacing(16);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("top-bar");

        Label nameLabel = new Label("Player: " + player.getName());
        nameLabel.getStyleClass().add("top-bar-label");

        refreshBalance(player);
        balanceLabel.getStyleClass().add("top-bar-balance");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button menuButton = new Button("Main Menu");
        menuButton.setOnAction(e -> onMainMenu.run());

        getChildren().addAll(nameLabel, balanceLabel, spacer, menuButton);
    }

    public void refreshBalance(Player player) {
        balanceLabel.setText("Balance: " + player.getBalance() + " coins");
    }
}
