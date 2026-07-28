package com.cardgames.games.war;

import com.cardgames.model.Card;
import com.cardgames.model.Player;
import com.cardgames.ui.MainMenuView;
import com.cardgames.ui.PlayerSession;
import com.cardgames.ui.SceneManager;
import com.cardgames.ui.TopBar;
import com.cardgames.ui.TutorialDialog;
import com.cardgames.util.CardRenderer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class WarView {

    private static final String GAME_NAME = "War";
    private static final String RULES = """
            Goal: flip a higher card than the dealer.

            Card ranking (low to high): 2, 3, 4, 5, 6, 7, 8, 9, 10, Jack, Queen, King, Ace. \
            Suits don't matter.

            1. Choose a wager and press "Play Round". You and the dealer each flip one card \
            from a freshly shuffled deck.
            2. Higher card wins the round. A win pays even money (1:1).
            3. If both cards tie, it's a "War"! Three cards are burned, then a new card is \
            flipped for each side. Every war along the way adds a full extra wager to the \
            eventual payout, so a war that goes on longer pays out more when you finally win it.
            4. If you lose (or lose the war), you forfeit the wager.
            """;

    public static void show() {
        Player player = PlayerSession.getCurrentPlayer();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        TopBar topBar = new TopBar(player, MainMenuView::show);
        root.setTop(topBar);

        Label title = new Label("War");
        title.getStyleClass().add("title-label");

        Label dealerLabel = new Label("Dealer's Flips");
        dealerLabel.getStyleClass().add("info-label");
        HBox dealerCards = new HBox(10);

        Label playerLabel = new Label("Your Flips");
        playerLabel.getStyleClass().add("info-label");
        HBox playerCards = new HBox(10);

        Label resultLabel = new Label("Place a wager and press Play Round.");
        resultLabel.getStyleClass().add("result-label");

        Spinner<Integer> wagerSpinner = new Spinner<>();
        wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                10, (int) Math.max(10, player.getBalance()), 10, 10));
        wagerSpinner.setEditable(true);
        wagerSpinner.setPrefWidth(120);

        Button playButton = new Button("Play Round");
        playButton.getStyleClass().add("primary-button");
        Button tutorialButton = new Button("How to Play");
        tutorialButton.setOnAction(e -> TutorialDialog.show(GAME_NAME, RULES));

        WarGame game = new WarGame();

        playButton.setOnAction(e -> {
            int wager = wagerSpinner.getValue();
            if (wager > player.getBalance()) {
                new Alert(Alert.AlertType.WARNING, "You can't wager more than your balance.").showAndWait();
                return;
            }

            WarGame.RoundResult result = game.playRound();
            renderFlips(playerCards, result.playerCards());
            renderFlips(dealerCards, result.dealerCards());

            double multiplier = WarGame.payoutMultiplier(result);
            long payout = Math.round(wager * multiplier);
            long delta = payout - wager;
            PlayerSession.adjustBalance(delta, "War", wager, payout);
            topBar.refreshBalance(player);

            String warNote = result.warCount() > 0
                    ? " after " + result.warCount() + " war" + (result.warCount() > 1 ? "s" : "") + "!"
                    : ".";
            String outcomeText = result.outcome() == WarGame.Outcome.PLAYER_WIN
                    ? "You win" + warNote : "Dealer wins" + warNote;
            resultLabel.setText(outcomeText + "  (" + (delta >= 0 ? "+" : "") + delta + " coins)");

            int max = (int) Math.max(10, player.getBalance());
            int initial = Math.max(10, Math.min(wagerSpinner.getValue(), max));
            wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, max, initial, 10));
        });

        HBox wagerBox = new HBox(10, new Label("Wager:"), wagerSpinner, playButton, tutorialButton);
        wagerBox.setAlignment(Pos.CENTER);

        VBox table = new VBox(16,
                dealerLabel, dealerCards,
                new Label(" "),
                playerLabel, playerCards,
                resultLabel, wagerBox);
        table.setAlignment(Pos.CENTER);
        table.setPadding(new Insets(20));
        table.getStyleClass().add("card-panel");

        VBox content = new VBox(20, title, table);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));
        root.setCenter(content);

        SceneManager.setRoot(root);
    }

    private static void renderFlips(HBox container, List<Card> cards) {
        container.getChildren().clear();
        for (Card card : cards) {
            container.getChildren().add(CardRenderer.faceUp(card));
        }
    }
}
