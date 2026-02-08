# Rummy Score Tracker (Offline)

An offline-first Android app (Kotlin + Jetpack Compose) for tracking rummy scores entered manually after each real-life round played with physical cards.

## Features

- Create a new game with a custom OUT score limit (default 201)
- Add 2+ players
- Enter round scores (winner gets 0, others positive)
- Automatic OUT detection (score >= OUT limit)
- Winner detection when only 1 player remains IN
- Undo last round
- Offline persistence with Room
- Load sample game for quick testing

## App Flow

1. **Home** -> New Game or load an existing one.
2. **New Game** -> Enter game name (optional), OUT limit, players.
3. **Game** -> Add rounds, view totals, track OUT/IN status.

## How to Start a New Game

1. Tap **New Game** on the Home screen.
2. Enter an optional game name and edit the OUT limit if needed.
3. Add at least 2 players.
4. Tap **Start Game**.

## How Scores Are Entered

1. Tap **Add Round**.
2. Enter scores for every **IN** player (non-negative integers).
3. The winner of the round must have **0** points.
4. Tap **Save Round**.

OUT players are shown as disabled and display `-` for that round.

## OUT Logic

- A player is marked **OUT** when their **total score >= OUT limit**.
- OUT players are greyed out and disabled for future rounds.
- The game ends when only one player remains **IN**.

## Undo Last Round

- Use **Undo Last Round** to remove the most recent round.
- Totals and OUT status are recalculated automatically.

## Sample Data (for Testing)

Tap **Load Sample Game** on the Home screen to create a game with the example scenario:

Players: A, B, C, D  
OUT Limit: 201

Round 1:
- A = 0
- B = 34
- C = 56
- D = 72

Round 2:
- A = 45
- B = 0
- C = 80
- D = 60

## Architecture

- **UI**: Jetpack Compose screens
- **ViewModel**: screen state + actions
- **Data**: Room database + DataStore settings

## Build & Run

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run on an emulator or device.

---

**Non-goals:** No gameplay validation, no card logic, no OCR, no online play.
