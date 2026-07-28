package com.cardgames.model.tarot;

/**
 * The 22 Major Arcana, each carrying a traditional meaning and a payout multiplier
 * applied to the player's wager when drawn in the Tarot Fortune mini-game.
 */
public enum MajorArcanaCard {
    THE_FOOL(0, "The Fool", "A leap into the unknown — you land exactly where you started.", 1.0),
    THE_MAGICIAN(1, "The Magician", "Willpower and manifestation earn a solid gain.", 1.1),
    THE_HIGH_PRIESTESS(2, "The High Priestess", "Hidden truths withhold part of your reward.", 0.7),
    THE_EMPRESS(3, "The Empress", "Abundance and fertility multiply your stake.", 1.4),
    THE_EMPEROR(4, "The Emperor", "Order and stability bring measured gains.", 1.05),
    THE_HIEROPHANT(5, "The Hierophant", "Convention offers only a modest return.", 0.8),
    THE_LOVERS(6, "The Lovers", "A fortunate union pays off.", 1.2),
    THE_CHARIOT(7, "The Chariot", "Willpower drives you to victory.", 1.3),
    STRENGTH(8, "Strength", "Quiet courage is rewarded.", 1.0),
    THE_HERMIT(9, "The Hermit", "Withdrawal costs you half your stake.", 0.5),
    WHEEL_OF_FORTUNE(10, "Wheel of Fortune", "The wheel turns in your favor — a major win!", 2.5),
    JUSTICE(11, "Justice", "Balance restores exactly what is owed.", 1.0),
    THE_HANGED_MAN(12, "The Hanged Man", "Sacrifice claims most of your wager.", 0.3),
    DEATH(13, "Death", "An ending, absolute. The wager is gone.", 0.0),
    TEMPERANCE(14, "Temperance", "Moderation preserves your stake.", 0.9),
    THE_DEVIL(15, "The Devil", "Temptation's chains are costly.", 0.4),
    THE_TOWER(16, "The Tower", "Sudden collapse wipes out the wager.", 0.0),
    THE_STAR(17, "The Star", "Hope shines brightly on your winnings.", 1.5),
    THE_MOON(18, "The Moon", "Illusion clouds part of your fortune.", 0.6),
    THE_SUN(19, "The Sun", "Radiant joy — the biggest payout in the deck!", 3.0),
    JUDGEMENT(20, "Judgement", "A favorable reckoning restores you well.", 1.3),
    THE_WORLD(21, "The World", "Completion brings rich fulfillment.", 1.8);

    private final int number;
    private final String cardName;
    private final String meaning;
    private final double payoutMultiplier;

    MajorArcanaCard(int number, String cardName, String meaning, double payoutMultiplier) {
        this.number = number;
        this.cardName = cardName;
        this.meaning = meaning;
        this.payoutMultiplier = payoutMultiplier;
    }

    public int getNumber() {
        return number;
    }

    public String getCardName() {
        return cardName;
    }

    public String getMeaning() {
        return meaning;
    }

    public double getPayoutMultiplier() {
        return payoutMultiplier;
    }

    public static MajorArcanaCard random() {
        MajorArcanaCard[] values = values();
        return values[(int) (Math.random() * values.length)];
    }
}
