# DoorDash: Scarers vs Laughers

A Java-based board game inspired by Monsters Inc. Two teams — Scarers and Laughers — compete across a dynamic board with special cells, cards, and monsters.

## Features
- Multiple monster types: Dasher, Dynamo, Schemer, MultiTasker
- Special board cells: ConveyorBelt, TransportCell, CardCell, DoorCell, ContaminationSock
- Action cards: ShieldCard, SwapperCard, ConfusionCard, EnergyStealCard, StartOverCard
- GUI with Monsters Inc themed assets
- CSV-based game data loading

## Project Structure
```
src/game/engine/       - Core game logic
src/game/engine/monsters/   - Monster classes
src/game/engine/cells/      - Board cell types
src/game/engine/cards/      - Card types
src/game/engine/exceptions/ - Custom exceptions
src/game/tests/        - Test files & GUI
```

## How to Run
Open in Eclipse or any Java IDE and run `MainApp.java` from `src/game/tests/gui/`.
