package com.cardgames.util;

import com.cardgames.model.Card;
import javafx.scene.control.Label;

/** Turns a Card (or a face-down placeholder) into a small styled JavaFX node. */
public final class CardRenderer {

    private CardRenderer() {
    }

    public static Label faceUp(Card card) {
        Label label = new Label(card.getDisplayLabel());
        label.getStyleClass().add("playing-card");
        label.getStyleClass().add(card.getSuit().isRed() ? "card-red" : "card-black");
        return label;
    }

    public static Label faceDown() {
        Label label = new Label("🂠");
        label.getStyleClass().add("playing-card");
        label.getStyleClass().add("card-black");
        return label;
    }
}
