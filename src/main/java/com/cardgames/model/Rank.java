package com.cardgames.model;

public enum Rank {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 10),
    QUEEN("Q", 10),
    KING("K", 10),
    ACE("A", 11);

    private final String label;
    private final int blackjackValue;

    Rank(String label, int blackjackValue) {
        this.label = label;
        this.blackjackValue = blackjackValue;
    }

    public String getLabel() {
        return label;
    }

    /** Base value used for Blackjack scoring (Ace defaults to 11; hand logic downgrades it to 1 as needed). */
    public int getBlackjackValue() {
        return blackjackValue;
    }

    /** War only cares about relative rank order; ordinal() already reflects TWO..ACE order. */
    public int getWarRank() {
        return ordinal();
    }
}
