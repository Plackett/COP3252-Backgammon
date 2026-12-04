# Backgammon
This is a Java application designed for JDK 27 for playing Backgammon. Backgammon is a two player game but one or zero player games can be played with the computer player options.

## Rules

### Gameplay Phases

The game follows a simple loop:

1. Roll the dice to get your moves for that turn.
2. Use those dice rolls to move pieces on your board (each move is independent).
3. End your turn when you run out of moves or you cannot take any more moves legally.

### Movement

 - The pieces are moved in a horseshoe shape.
 - In my game's case it is top right to bottom right for white and bottom right to top right for black.

### Winning

 - Once you move all of your pieces to the last six points of the board you can start bearing pieces off of the board.
 - After all 15 of your pieces are off of the board, you win!
 - Exact rolls can take pieces off of the board but rolls that are overkill can only be used on your furthest back pieces.

### Capturing Opponent Pieces

 - A single checker on a point is called a **blot**.
 - Landing on an opponents blot will send that checker to the **bar** (the center of the board).
 - You must move all of your checkers off of the bar before you can move anything else during your turn.
 - Having two or more checkers on a single point will protect you from capture.

## How to use the interface

 - There is an initial setup menu that lets you select the players for your game and whether it is local or networked.
 - Networked Play currently is only supported for Human players not Computer players.

### Local Play
 - Select the Local Radio button at the top.
 - Select either Human or CPU for player one and player two then hit Play for local play.
 - Turns will be taken every time the "End Turn" button is pressed in the bottom right of the screen.

### Network Play
 - Select the Network Radio button at the top.
 - Type in an ip address and a port number or leave them blank for the default: (`localhost` and port `42424`)
 - Click Host to host a game (you will be white) or Join to attempt to join a game at that address (you will be black).

## How to compile and run

1. Ensure JDK 27 is installed in your environment.
2. Run `javac ./*.java`
3. Run `jar cfm hwx.jar manifest.mf ./*`
4. To launch the game at any time just run `java -jar hwx.jar` and the other files can be deleted.

## Extra features

 - Undo Move button that allows you to undo your current move even in a Network Game.
 - Online play through the Network Play option.
 - Computer player option for singleplayer games. 

## Division of Labor

 - Niko Krinos - Art (Programs Used: Krita)
 - Niko Krinos - Programming (Programs Used: Neovim)
