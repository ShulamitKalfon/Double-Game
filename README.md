## 🎮 DOUBLE
- [▶ Play now!!][(https://shulamitkalfon.github.io/שם-הריפו/)](https://github.com/ShulamitKalfon/Double-Game/commit/c1cefca343ac1b7b09f51bcdaa3f45b6d0cbd11b)

# Double-Game

A Java & JavaFX desktop application that generates a playable 55-card matching deck (inspired by Dobble / Spot It!), where every pair of cards shares **exactly one** symbol.

## Features
- **Interactive Shape Picker (`ShapePicker.java`)**: Allows selecting 57 unique vector shapes from a gallery of 100 custom JavaFX shapes.
- **Mathematical Deck Generator (`CreateDeck.java`)**: Constructs 55 cards with 8 symbols per card, guaranteeing a single common symbol between any two cards.
- **Printable PDF Export (`PrintDeck.java`)**: Renders circular cards and exports them to an A4 multi-page PDF file (6 cards per page).
- **End-to-End Validation (`DoubleGame.java`)**: Verifies symbol uniqueness, deck validity, and PDF structure before saving.

## Project Structure
- `DoubleGame.java` – Main entry point and workflow orchestration.
- `ShapePicker.java` – JavaFX GUI for choosing 57 shapes.
- `CreateDeck.java` – Combinatorial algorithm building the 55×8 card matrix.
- `PrintDeck.java` – Renders cards and writes the PDF output.

## Requirements
- Java 17+
- JavaFX SDK (configured in your IDE or module path)

## How to Run
1. Compile all `.java` files with JavaFX modules enabled.
2. Run `DoubleGame`:
   ```bash
   java --module-path /path/to/javafx/lib --add-modules javafx.controls DoubleGame
## About the Game
It has fascinated me since I was four:
a game of large cards, eight symbols on each, and a simple challenge requiring a sharp eye—finding what two cards havein common.
I loved playing it over and over, and as I grew older,
my curiosity only deepened: how could you build an entire deck where every pair of cards shares one—and only one—symbol, with no mistakes and no duplicates?
So I laid out the cards, pieced the puzzle together, and uncovered the algorithm behind the magic. Now it’s your turn to play:
pick your symbols, click a button, and get a print-ready PDF of the cards you’ve designed yourself.
