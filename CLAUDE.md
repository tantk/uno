# CLAUDE.md

## Project Overview

UNO card game implementation in Java. Console-based application that models the core game logic including players, cards, deck management, and game state. Educational/university project.

## Build & Run

**Build system**: Apache Ant with NetBeans project configuration

```bash
# Build the project
ant build

# Clean and rebuild
ant clean build

# Run via Ant
ant run

# Run the JAR directly
java -jar dist/UnoJavaApplication.jar
```

**Java version**: Java 8 (source and target level 1.8)
**Main class**: `unojavaapplication.UnoJavaApplication`
**Source encoding**: UTF-8

## Project Structure

```
src/
└── unojavaapplication/
    ├── UnoJavaApplication.java          # Entry point - sets up players and runs game
    ├── Model/
    │   ├── Card.java                    # Card with Type and Color enums
    │   ├── Player.java                  # Player identity and hand management
    │   ├── PlayerHand.java              # Extends pileOfCards for player hands
    │   ├── pileOfCards.java             # Abstract base class for card collections (LinkedList)
    │   ├── Deck.java                    # Extends pileOfCards, generates full UNO deck
    │   ├── DiscardPile.java             # Extends pileOfCards
    │   └── UNOGame.java                 # Game orchestrator (setup, play, state management)
    └── utility/
        └── utility.java                 # Random number generation helper
```

**Key directories**:
- `src/` - Java source files
- `build/` - Compiled .class files (generated)
- `dist/` - Built JAR output (generated)
- `nbproject/` - NetBeans IDE configuration and Ant build implementation

## Architecture

- **Inheritance hierarchy**: `pileOfCards` (abstract) -> `Deck`, `PlayerHand`, `DiscardPile`
- **Card collections** use `LinkedList` internally (optimized for draw/remove operations)
- **Card.Type enum**: ZERO through NINE, SKIP, REVERSE, DRAWTWO, AnyColor, DRAWFOUR
- **Card.Color enum**: RED, ORANGE, GREEN, BLUE, WILDCARD
- **UNOGame.GameStatus enum**: waiting, started, ended

## Code Conventions

- Package name: `unojavaapplication` (lowercase)
- Model classes in `unojavaapplication.Model` subpackage
- Some class names use lowercase start (`pileOfCards`, `utility`) - maintain this existing convention
- No external dependencies - standard library only (java.util, java.lang)
- No tests, linting, or CI/CD configured

## Development Notes

- No test framework is set up; `test/` directory referenced in config but does not exist
- No formatting or linting tools configured; follow existing code style
- Scoring: number cards = face value (0-9), action cards = 20 points, wild cards = 50 points
- Deck generation: 2 of each card per color (except ZERO which has 1 per color), plus wild cards
