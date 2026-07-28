package com.cardgames.ui;

import com.cardgames.games.blackjack.BlackjackView;
import com.cardgames.games.tarot.TarotView;
import com.cardgames.games.war.WarView;
import com.cardgames.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/** Landing screen after login: launch a game, view the leaderboard, or switch players. */
public class MainMenuView {

    public static void show() {
        Player player = PlayerSession.getCurrentPlayer();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        TopBar topBar = new TopBar(player, MainMenuView::show);
        root.setTop(topBar);

        Label title = new Label("Choose a Game");
        title.getStyleClass().add("title-label");

        Button blackjackButton = menuButton("Blackjack", BlackjackView::show);
        Button warButton = menuButton("War", WarView::show);
        Button tarotButton = menuButton("Tarot Fortune", TarotView::show);
        Button leaderboardButton = menuButton("Leaderboard", LeaderboardView::show);
        Button switchPlayerButton = menuButton("Switch Player", LoginView::show);
        Button exitButton = menuButton("Exit", () -> System.exit(0));

        VBox menu = new VBox(14, title, blackjackButton, warButton, tarotButton,
                leaderboardButton, switchPlayerButton, exitButton);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(30));
        menu.getStyleClass().add("card-panel");
        menu.setMaxWidth(360);

        BorderPane center = new BorderPane(menu);
        center.setPadding(new Insets(30));
        BorderPane.setAlignment(menu, Pos.CENTER);
        root.setCenter(center);

        SceneManager.setRoot(root);
    }

    private static Button menuButton(String label, Runnable action) {
        Button button = new Button(label);
        button.getStyleClass().add("menu-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }
}
