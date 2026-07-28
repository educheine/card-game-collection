package com.cardgames.games.blackjack;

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

import java.util.concurrent.atomic.AtomicReference;

public class BlackjackView {

    private static final String GAME_NAME = "Blackjack";
    private static final String RULES = """
            Goal: get a hand value closer to 21 than the dealer, without going over.

            Card values: 2-10 are face value, Jack/Queen/King are worth 10, and Aces are \
            worth 11 or 1 (whichever helps your hand more).

            1. Choose a wager and press "Deal". You and the dealer each receive two cards; \
            one of the dealer's cards stays face down.
            2. On your turn, press "Hit" to take another card, or "Stand" to keep your current hand.
            3. If your hand goes over 21, you "bust" and lose the wager immediately.
            4. Once you stand, the dealer reveals its hidden card and must keep hitting until \
            its hand totals 17 or more.
            5. A two-card 21 is a "Blackjack" and pays 3:2. A normal win pays 1:1. A tie \
            ("push") returns your wager. Losing forfeits the wager.
            """;

    public static void show() {
        Player player = PlayerSession.getCurrentPlayer();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        TopBar topBar = new TopBar(player, MainMenuView::show);
        root.setTop(topBar);

        Label title = new Label("Blackjack");
        title.getStyleClass().add("title-label");

        Label dealerLabel = new Label("Dealer");
        dealerLabel.getStyleClass().add("info-label");
        HBox dealerCards = new HBox(10);
        Label dealerScoreLabel = new Label();
        dealerScoreLabel.getStyleClass().add("info-label");

        Label playerLabel = new Label("You");
        playerLabel.getStyleClass().add("info-label");
        HBox playerCards = new HBox(10);
        Label playerScoreLabel = new Label();
        playerScoreLabel.getStyleClass().add("info-label");

        Label resultLabel = new Label("Place a wager and press Deal to begin.");
        resultLabel.getStyleClass().add("result-label");

        Spinner<Integer> wagerSpinner = new Spinner<>();
        wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                10, (int) Math.max(10, player.getBalance()), 10, 10));
        wagerSpinner.setEditable(true);
        wagerSpinner.setPrefWidth(120);

        Button dealButton = new Button("Deal");
        dealButton.getStyleClass().add("primary-button");
        Button hitButton = new Button("Hit");
        Button standButton = new Button("Stand");
        Button tutorialButton = new Button("How to Play");
        hitButton.setDisable(true);
        standButton.setDisable(true);

        AtomicReference<BlackjackGame> gameRef = new AtomicReference<>();
        AtomicReference<Integer> wagerRef = new AtomicReference<>(0);

        tutorialButton.setOnAction(e -> TutorialDialog.show(GAME_NAME, RULES));

        dealButton.setOnAction(e -> {
            int wager = wagerSpinner.getValue();
            if (wager > player.getBalance()) {
                new Alert(Alert.AlertType.WARNING, "You can't wager more than your balance.").showAndWait();
                return;
            }
            wagerRef.set(wager);
            BlackjackGame game = new BlackjackGame();
            gameRef.set(game);
            game.dealInitialHands();

            renderHand(playerCards, game.getPlayerHand(), true);
            renderHand(dealerCards, game.getDealerHand(), false);
            playerScoreLabel.setText("Score: " + BlackjackGame.bestScore(game.getPlayerHand()));
            dealerScoreLabel.setText("Score: ?");
            resultLabel.setText("Wager placed: " + wager + " coins. Hit or Stand?");

            dealButton.setDisable(true);
            hitButton.setDisable(false);
            standButton.setDisable(false);
        });

        hitButton.setOnAction(e -> {
            BlackjackGame game = gameRef.get();
            game.playerHit();
            renderHand(playerCards, game.getPlayerHand(), true);
            int score = BlackjackGame.bestScore(game.getPlayerHand());
            playerScoreLabel.setText("Score: " + score);
            if (score > 21) {
                finishRound(game, wagerRef.get(), player, topBar, dealerCards, dealerScoreLabel,
                        resultLabel, dealButton, hitButton, standButton, wagerSpinner);
            }
        });

        standButton.setOnAction(e -> {
            BlackjackGame game = gameRef.get();
            game.dealerPlay();
            finishRound(game, wagerRef.get(), player, topBar, dealerCards, dealerScoreLabel,
                    resultLabel, dealButton, hitButton, standButton, wagerSpinner);
        });

        HBox wagerBox = new HBox(10, new Label("Wager:"), wagerSpinner, dealButton, hitButton, standButton, tutorialButton);
        wagerBox.setAlignment(Pos.CENTER);

        VBox table = new VBox(16,
                dealerLabel, dealerCards, dealerScoreLabel,
                new Label(" "),
                playerLabel, playerCards, playerScoreLabel,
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

    private static void finishRound(BlackjackGame game, int wager, Player player, TopBar topBar,
                                      HBox dealerCards, Label dealerScoreLabel, Label resultLabel,
                                      Button dealButton, Button hitButton, Button standButton,
                                      Spinner<Integer> wagerSpinner) {
        renderHand(dealerCards, game.getDealerHand(), true);
        dealerScoreLabel.setText("Score: " + BlackjackGame.bestScore(game.getDealerHand()));

        BlackjackGame.Outcome outcome = game.determineOutcome();
        double multiplier = BlackjackGame.payoutMultiplier(outcome);
        long payout = Math.round(wager * multiplier);
        long delta = payout - wager;

        PlayerSession.adjustBalance(delta, "Blackjack", wager, payout);
        topBar.refreshBalance(player);

        resultLabel.setText(describe(outcome) + "  (" + (delta >= 0 ? "+" : "") + delta + " coins)");

        dealButton.setDisable(false);
        hitButton.setDisable(true);
        standButton.setDisable(true);

        int max = (int) Math.max(10, player.getBalance());
        int initial = Math.max(10, Math.min(wagerSpinner.getValue(), max));
        wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, max, initial, 10));
    }

    private static String describe(BlackjackGame.Outcome outcome) {
        return switch (outcome) {
            case PLAYER_BLACKJACK -> "Blackjack! You win 3:2!";
            case PLAYER_WIN -> "You win!";
            case DEALER_BUST -> "Dealer busts — you win!";
            case PUSH -> "Push — your wager is returned.";
            case DEALER_WIN -> "Dealer wins.";
            case PLAYER_BUST -> "You busted!";
        };
    }

    private static void renderHand(HBox container, java.util.List<Card> hand, boolean revealAll) {
        container.getChildren().clear();
        for (int i = 0; i < hand.size(); i++) {
            if (!revealAll && i == 1) {
                container.getChildren().add(CardRenderer.faceDown());
            } else {
                container.getChildren().add(CardRenderer.faceUp(hand.get(i)));
            }
        }
    }
}
