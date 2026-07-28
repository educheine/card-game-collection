package com.cardgames.games.tarot;

import com.cardgames.model.Player;
import com.cardgames.model.tarot.MajorArcanaCard;
import com.cardgames.ui.MainMenuView;
import com.cardgames.ui.PlayerSession;
import com.cardgames.ui.SceneManager;
import com.cardgames.ui.TopBar;
import com.cardgames.ui.TutorialDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class TarotView {

    private static final String GAME_NAME = "Tarot Fortune";
    private static final String RULES = """
            Goal: let the cards decide your luck.

            1. Choose a wager and press "Draw Card". One of the 22 Major Arcana cards is \
            drawn at random.
            2. Every card has its own fixed payout multiplier based on its traditional \
            meaning — from disastrous cards like The Tower and Death (you lose the wager) \
            to glorious cards like The Sun (a huge payout).
            3. Your payout is your wager multiplied by that card's multiplier. There's no \
            skill involved — it's pure fortune.
            4. Press "Card Guide" at any time to see every Major Arcana card and its multiplier.
            """;

    public static void show() {
        Player player = PlayerSession.getCurrentPlayer();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        TopBar topBar = new TopBar(player, MainMenuView::show);
        root.setTop(topBar);

        Label title = new Label("Tarot Fortune");
        title.getStyleClass().add("title-label");

        VBox tarotCard = new VBox(8);
        tarotCard.getStyleClass().add("tarot-card");
        tarotCard.setAlignment(Pos.CENTER);
        Label cardNameLabel = new Label("?");
        cardNameLabel.getStyleClass().add("tarot-card-name");
        Label cardMeaningLabel = new Label("Draw a card to reveal your fortune.");
        cardMeaningLabel.getStyleClass().add("tarot-card-meaning");
        cardMeaningLabel.setWrapText(true);
        cardMeaningLabel.setMaxWidth(140);
        tarotCard.getChildren().addAll(cardNameLabel, cardMeaningLabel);

        Label resultLabel = new Label("Place a wager and press Draw Card.");
        resultLabel.getStyleClass().add("result-label");

        Spinner<Integer> wagerSpinner = new Spinner<>();
        wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                10, (int) Math.max(10, player.getBalance()), 10, 10));
        wagerSpinner.setEditable(true);
        wagerSpinner.setPrefWidth(120);

        Button drawButton = new Button("Draw Card");
        drawButton.getStyleClass().add("primary-button");
        Button tutorialButton = new Button("How to Play");
        tutorialButton.setOnAction(e -> TutorialDialog.show(GAME_NAME, RULES));
        Button guideButton = new Button("Card Guide");
        guideButton.setOnAction(e -> showCardGuide());

        TarotGame game = new TarotGame();

        drawButton.setOnAction(e -> {
            int wager = wagerSpinner.getValue();
            if (wager > player.getBalance()) {
                new Alert(Alert.AlertType.WARNING, "You can't wager more than your balance.").showAndWait();
                return;
            }

            TarotGame.DrawResult result = game.draw(wager);
            MajorArcanaCard card = result.card();
            cardNameLabel.setText(card.getNumber() + " — " + card.getCardName());
            cardMeaningLabel.setText(card.getMeaning());

            long delta = result.payout() - result.wager();
            PlayerSession.adjustBalance(delta, "Tarot Fortune", result.wager(), result.payout());
            topBar.refreshBalance(player);

            resultLabel.setText(String.format("Multiplier x%.2f — payout %d coins  (%s%d coins)",
                    card.getPayoutMultiplier(), result.payout(), delta >= 0 ? "+" : "", delta));

            int max = (int) Math.max(10, player.getBalance());
            int initial = Math.max(10, Math.min(wagerSpinner.getValue(), max));
            wagerSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, max, initial, 10));
        });

        HBox wagerBox = new HBox(10, new Label("Wager:"), wagerSpinner, drawButton, tutorialButton, guideButton);
        wagerBox.setAlignment(Pos.CENTER);

        VBox table = new VBox(16, tarotCard, resultLabel, wagerBox);
        table.setAlignment(Pos.CENTER);
        table.setPadding(new Insets(20));
        table.getStyleClass().add("card-panel");

        VBox content = new VBox(20, title, table);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));
        root.setCenter(content);

        SceneManager.setRoot(root);
    }

    private static void showCardGuide() {
        StringBuilder sb = new StringBuilder();
        for (MajorArcanaCard card : MajorArcanaCard.values()) {
            sb.append(String.format("%d. %-20s x%.2f — %s%n",
                    card.getNumber(), card.getCardName(), card.getPayoutMultiplier(), card.getMeaning()));
        }
        Text text = new Text(sb.toString());
        text.setWrappingWidth(460);
        TextFlow flow = new TextFlow(text);
        flow.setStyle("-fx-padding: 8;");
        ScrollPane scrollPane = new ScrollPane(flow);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefSize(500, 420);

        Alert alert = new Alert(Alert.AlertType.NONE, "", javafx.scene.control.ButtonType.OK);
        alert.setTitle("Tarot Fortune — Card Guide");
        alert.setHeaderText("The 22 Major Arcana");
        alert.getDialogPane().setContent(scrollPane);
        alert.getDialogPane().getStylesheets().add(
                TarotView.class.getResource("/com/cardgames/styles.css").toExternalForm());
        alert.showAndWait();
    }
}
