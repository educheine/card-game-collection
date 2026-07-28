package com.cardgames.games.tarot;

import com.cardgames.model.tarot.MajorArcanaCard;

/** Draws one Major Arcana card and pays out based on that card's fixed multiplier. */
public class TarotGame {

    public record DrawResult(MajorArcanaCard card, long wager, long payout) {
    }

    public DrawResult draw(long wager) {
        MajorArcanaCard card = MajorArcanaCard.random();
        long payout = Math.round(wager * card.getPayoutMultiplier());
        return new DrawResult(card, wager, payout);
    }
}
