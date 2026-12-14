# ChessMaster

ChessMaster is a local, two-player chess application with a Java Swing interface. Players take turns on the same computer. The application stores saved board positions and the player to move in a MySQL database.

## Features

- Start a new game and play on an 8 × 8 graphical board.
- Select pieces and destinations with the mouse; the board orientation changes with the turn.
- Move pieces using the movement rules implemented in the application.
- Promote a pawn to a queen, rook, bishop, or knight.
- Save a game, view saved games, load a saved position, or delete a saved game.
- Display chess pieces from the image files in `src/assets`.

## Technology and project structure

- **Java Swing** provides the desktop interface.
- **`Board`** stores the position in a two-dimensional `Piece` array, validates implemented moves, and serializes/deserializes the position for persistence.
- **`Piece`, `PieceColor`, and `PieceType`** model chess pieces and their properties.
- **`ChessBoard`, `MainMenuPanel`, and `LoadGamePanel`** provide the game and menu screens.
- **`JDBC` and `SavedGame`** handle MySQL persistence. JDBC prepared statements are used for database operations.
- The project also uses Java enums, a record, collections, and lambdas for UI callbacks.

## Data flow

The Swing game screen sends selected board coordinates to `Board`, which checks the implemented movement rules and updates the position. When a game is saved, `Board` serializes the 64 squares and `JDBC` stores that state with the current turn. When loading, `JDBC` retrieves the saved record, `Board` deserializes its position, and the game screen redraws the board.

## Requirements

- JDK 21 or later.
- A running MySQL server.
- The MySQL Connector/J driver at `lib/mysql-connector.jar` (included in this repository).

## Database setup

Create the database before launching the application:

```sql
CREATE DATABASE chess_db;
```

Check the connection URL, username, and password in `src/com/mychess/database/JDBC.java` and update them for your local MySQL setup. The application creates the `saved_games` table if it does not already exist. The configured database user needs permission to create and modify tables and saved-game records.

## Build and run (Windows PowerShell)

Run these commands from the repository root:

```powershell
New-Item -ItemType Directory -Force build
$javaFiles = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector.jar" -d build $javaFiles
Copy-Item -Path src\assets -Destination build\assets -Recurse
java -cp "build;lib\mysql-connector.jar" com.mychess.Main
```

The image files are copied to the classpath because the application loads them from `/assets`. The MySQL connector must also be on the runtime classpath.

## How to use

1. Launch the application and choose **New Game**.
2. Click one of your pieces, then click a destination square. Turns alternate between White and Black.
3. Use **Save** to store the current position and turn in MySQL.
4. Return to the menu and choose **Load Game** to refresh the saved-game list. Select a game to load it or delete it.

Saved games currently use the name `SaveGame`; the application does not prompt for a custom name.

## Current limitations

- Check, checkmate, and en passant are not implemented.
- Move validation does not enforce all standard chess legality rules, including all king-safety and castling restrictions. This is a learning project and should not be treated as a complete tournament-rules chess engine.
- No automated test suite is included in the repository.
- Database errors are printed to the console; database-backed features require a reachable, correctly configured MySQL server.
