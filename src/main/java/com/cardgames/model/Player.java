package com.cardgames.model;

/** In-memory representation of the active player profile, backed by the players table. */
public class Player {
    private final int id;
    private final String name;
    private long balance;
    private long peakBalance;

    public Player(int id, String name, long balance, long peakBalance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.peakBalance = peakBalance;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getBalance() {
        return balance;
    }

    public long getPeakBalance() {
        return peakBalance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
        if (balance > peakBalance) {
            peakBalance = balance;
        }
    }

    public void adjustBalance(long delta) {
        setBalance(balance + delta);
    }
}
