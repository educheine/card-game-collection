package com.cardgames.db;

public record LeaderboardEntry(String name, long peakBalance, long currentBalance, int gamesPlayed) {
}
