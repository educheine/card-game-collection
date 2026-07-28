package com.cardgames.games.war;

import com.cardgames.model.Card;
import com.cardgames.model.Deck;

import java.util.ArrayList;
import java.util.List;

/**
 * Casino-style single-round War: player and dealer each flip one card, higher rank wins.
 * A tie triggers a "War" — three cards are burned and a new card is flipped — which raises the payout.
 */
public class WarGame {

    public enum Outcome { PLAYER_WIN, DEALER_WIN }

    public record RoundResult(Outcome outcome, int warCount, List<Card> playerCards, List<Card> dealerCards) {
    }

    private final Deck deck = new Deck();

    public RoundResult playRound() {
        List<Card> playerCards = new ArrayList<>();
        List<Card> dealerCards = new ArrayList<>();
        int warCount = 0;

        Card playerCard = deck.draw();
        Card dealerCard = deck.draw();
        playerCards.add(playerCard);
        dealerCards.add(dealerCard);

        while (playerCard.getRank().getWarRank() == dealerCard.getRank().getWarRank()) {
            warCount++;
            for (int i = 0; i < 3; i++) {
                deck.draw();
                deck.draw();
            }
            playerCard = deck.draw();
            dealerCard = deck.draw();
            playerCards.add(playerCard);
            dealerCards.add(dealerCard);
        }

        Outcome outcome = playerCard.getRank().getWarRank() > dealerCard.getRank().getWarRank()
                ? Outcome.PLAYER_WIN : Outcome.DEALER_WIN;
        return new RoundResult(outcome, warCount, List.copyOf(playerCards), List.copyOf(dealerCards));
    }

    /** Base win pays even money (2x wager back); every war along the way adds a full extra wager to the payout. */
    public static double payoutMultiplier(RoundResult result) {
        if (result.outcome() == Outcome.DEALER_WIN) {
            return 0.0;
        }
        return 2.0 + result.warCount();
    }
}
