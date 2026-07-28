package com.cardgames.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Standard 52-card deck. Reshuffles a fresh set of cards whenever it runs out. */
public class Deck {
    private final Deque<Card> cards = new ArrayDeque<>();

    public Deck() {
        reset();
    }

    public void reset() {
        List<Card> fresh = new ArrayList<>(52);
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                fresh.add(new Card(suit, rank));
            }
        }
        Collections.shuffle(fresh);
        cards.clear();
        cards.addAll(fresh);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            reset();
        }
        return cards.pop();
    }

    public int remaining() {
        return cards.size();
    }
}
