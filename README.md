# Card Game Collection

**Student:** Eshan Ducheine

A JavaFX desktop app with a small collection of card games, a persistent coin currency
system, and a local leaderboard — all backed by SQLite.

## Description

Card Game Collection is a single-player casino-style desktop app built for a Java course
project. Players create a named profile, receive a starting balance of in-game coins, and
can spend those coins across three different card games. Every result is persisted to a
local SQLite database, so balances and leaderboard standing carry over between sessions.

## Features

- **Blackjack** — standard casino rules, dealer stands on 17, blackjack pays 3:2.
- **War** — single-round flip-off; ties trigger a "War" that raises the payout.
- **Tarot Fortune** — draw one of the 22 Major Arcana; each card has its own fixed payout
  multiplier (from a total wipeout on The Tower/Death to a 3x jackpot on The Sun).
- **Persistent currency system** — new players start with 1000 coins; every wager, win,
  and loss is saved to SQLite and reloaded on the next launch.
- **Leaderboard** — ranks every player profile ever created on this machine by their
  all-time peak balance, alongside current balance and games played.
- **In-app tutorials** — every game has a "How to Play" button with full rules, and Tarot
  Fortune adds a "Card Guide" listing all 22 Major Arcana and their multipliers.
- **Multi-profile support** — switch between player profiles from the main menu at any time.

## Requirements

- Java 21 (JDK)
- Maven 3.9+

If you already have a JDK 21+ and Maven installed via the standard installers (Oracle,
Adoptium/Temurin, or your school's provided JDK), `mvn javafx:run` below should just work —
skip straight to Running.

### macOS + Homebrew note

If you install Java via `brew install openjdk@21`, Homebrew treats it as "keg-only" (it
won't link `java` onto your PATH automatically, since it's an alternate version) and
`mvn`/`java` will silently fail to find it. Fix it by adding these to your shell profile
(`~/.zshrc` on modern macOS):

```bash
brew install openjdk@21 maven
export JAVA_HOME="/opt/homebrew/opt/openjdk@21"   # Apple Silicon
# export JAVA_HOME="/usr/local/opt/openjdk@21"    # Intel Mac
export PATH="$JAVA_HOME/bin:$PATH"
```

Open a new terminal (or `source ~/.zshrc`) afterward so the change takes effect. This is a
one-time environment fix on whichever machine you're building on — it's not part of the
project itself.

## Running

```bash
mvn javafx:run
```

## Building a standalone jar

```bash
mvn clean package
java -jar target/card-game-collection-1.0.0.jar
```

## Project layout

```
src/main/java/com/cardgames/
  Main.java, Launcher.java     — application entry points
  model/                       — Card, Deck, Player, MajorArcanaCard
  db/                          — SQLite schema, PlayerDAO, LeaderboardDAO
  games/blackjack/             — Blackjack rules + JavaFX screen
  games/war/                   — War rules + JavaFX screen
  games/tarot/                 — Tarot Fortune rules + JavaFX screen
  ui/                          — main menu, login, leaderboard, shared components
  util/                        — card rendering helper
src/main/resources/com/cardgames/styles.css
```
