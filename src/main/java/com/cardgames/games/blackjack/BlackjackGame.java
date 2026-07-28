package com.cardgames.games.blackjack;

import com.cardgames.model.Card;
import com.cardgames.model.Deck;
import com.cardgames.model.Rank;

import java.util.ArrayList;
import java.util.List;

/** Standard casino Blackjack rules: dealer stands on 17+, natural blackjack pays 3:2. */
public class BlackjackGame {

    public enum Outcome { PLAYER_BLACKJACK, PLAYER_WIN, DEALER_WIN, PUSH, PLAYER_BUST, DEALER_BUST }

    private final Deck deck = new Deck();
    private final List<Card> playerHand = new ArrayList<>();
    private final List<Card> dealerHand = new ArrayList<>();

    public void dealInitialHands() {
        playerHand.clear();
        dealerHand.clear();
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());
        playerHand.add(deck.draw());
        dealerHand.add(deck.draw());
    }

    public Card playerHit() {
        Card card = deck.draw();
        playerHand.add(card);
        return card;
    }

    /** Dealer draws until reaching a hard 17 or higher. */
    public void dealerPlay() {
        while (bestScore(dealerHand) < 17) {
            dealerHand.add(deck.draw());
        }
    }

    public Outcome determineOutcome() {
        int playerScore = bestScore(playerHand);
        int dealerScore = bestScore(dealerHand);

        if (playerScore > 21) {
            return Outcome.PLAYER_BUST;
        }
        boolean playerBlackjack = playerScore == 21 && playerHand.size() == 2;
        boolean dealerBlackjack = dealerScore == 21 && dealerHand.size() == 2;

        if (playerBlackjack && !dealerBlackjack) {
            return Outcome.PLAYER_BLACKJACK;
        }
        if (dealerScore > 21) {
            return Outcome.DEALER_BUST;
        }
        if (playerBlackjack && dealerBlackjack) {
            return Outcome.PUSH;
        }
        if (playerScore > dealerScore) {
            return Outcome.PLAYER_WIN;
        }
        if (playerScore < dealerScore) {
            return Outcome.DEALER_WIN;
        }
        return Outcome.PUSH;
    }

    /** Returns the payout multiplier applied to the wager (0 = total loss, 1 = push, 2 = even-money win, 2.5 = blackjack). */
    public static double payoutMultiplier(Outcome outcome) {
        return switch (outcome) {
            case PLAYER_BLACKJACK -> 2.5;
            case PLAYER_WIN, DEALER_BUST -> 2.0;
            case PUSH -> 1.0;
            case DEALER_WIN, PLAYER_BUST -> 0.0;
        };
    }

    public static int bestScore(List<Card> hand) {
        int total = 0;
        int aceCount = 0;
        for (Card card : hand) {
            total += card.getRank().getBlackjackValue();
            if (card.getRank() == Rank.ACE) {
                aceCount++;
            }
        }
        while (total > 21 && aceCount > 0) {
            total -= 10;
            aceCount--;
        }
        return total;
    }

    public List<Card> getPlayerHand() {
        return playerHand;
    }

    public List<Card> getDealerHand() {
        return dealerHand;
    }
}
