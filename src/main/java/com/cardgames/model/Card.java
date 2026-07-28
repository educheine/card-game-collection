package com.cardgames.model;

public final class Card {
    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public String getDisplayLabel() {
        return rank.getLabel() + suit.getSymbol();
    }

    @Override
    public String toString() {
        return rank.getLabel() + " of " + suit.getDisplayName();
    }
}
