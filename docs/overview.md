# Overview

This document describes the rules of the game, how its mechanics work and how the code is organised.

## Rules

You steer Rockford through a cave. Collect the diamonds, then leave through the exit door.

- **Diamonds:** you have to collect as many diamonds as the level started with. The score counts every
  diamond you collect.
- **Exit:** a level has at most **one exit door**. It appears once you have collected enough diamonds.
  A second exit is not allowed, so collecting further diamonds, for example ones made by a magic wall,
  does not add another one.
- **Winning:** walk into the exit door.
- **Losing:** a falling boulder or diamond hits Rockford. There are no lives and there is no time limit.

### Controls

- **Arrow keys:** move Rockford, or push a boulder sideways.
- **Pause:** pause or resume.
- **Restart:** load the level again.
- **Menu:** return to the menu.

## Mechanics

The cave is a grid of cells, each holding one element. A steel wall surrounds every level.

### Elements

Rockford can enter these:

- **Empty space:** boulders and diamonds fall into it.
- **Dirt:** is dug away, and holds up whatever lies on it.
- **Diamond:** entering collects it. Falls and rolls like a boulder.
- **Exit door:** entering wins. Appears during the game.

He cannot enter these, and running into a wall makes a sound:

- **Boulder:** falls, rolls and can be pushed.
- **Brick wall:** is destroyed by a boulder or diamond that falls on it.
- **Magic wall:** lets boulders through, see below.
- **Expanding wall:** grows sideways into empty space, one cell to each side per step.
- **Steel wall:** cannot be destroyed by falling elements.

### Falling, rolling and pushing

Boulders and diamonds are updated in steps. In each step one of them does the first of these that applies:

1. **Fall** one cell if the cell below is empty.
2. **Roll** if it lies on a boulder: diagonally down to the left if that cell is empty, otherwise to the
   right if that one is.
3. **Hit Rockford** if it is falling and he is below. The surrounding 3×3 cells explode and the game is lost.
4. **Enter a magic wall** if it lies on one, see below.
5. **Smash** what is below if it is falling and that element is a brick wall or a diamond. Both disappear.
6. **Be pushed** one cell if Rockford is next to it, moving or pressing towards it, and the cell on its other side is
   empty.

Something that merely rests above Rockford does not hurt him: it has to be falling.

Each element acts at most once per step, also when it moved or appeared in a cell that is examined later in
the same step.

### Magic wall

A boulder on a magic wall passes through if the cell below the wall is empty or dirt:

- A **convertible** boulder comes out as a diamond below the wall.
- Any other boulder disappears.

Whether a boulder is convertible is stored in the level file. Diamonds do not pass through.

### Exit placement

The exit is put on a random cell inside the border, but never on the cell Rockford is on. It replaces
whatever was there.

## Levels

Five levels ship with the game. Levels saved in the editor go to `~/.boulderdash/levels`; the system
property `boulderdash.levels.dir` selects another folder. A saved level with the same number as a
bundled one takes precedence over it.

### Level editor

- Move the cursor with the arrow keys and place the selected element with the space bar.
- Shift switches continuous placement on and off.
- A level can only be saved with at least 3 diamonds and with Rockford. It can hold only one Rockford.
- **Delete** removes your saved level. A bundled level cannot be deleted; deleting your changed copy of it
  brings the original back.
- A level file that cannot be loaded is reported, and can be removed with **Delete**.
- A level file without Rockford can be opened in the editor, but not be played.

### File format

Each level is an XML file named `levelNN.xml`:

```xml
<bd-level xmlns="fr.enssat.boulderdash">
    <name>Unknown Level Name</name>
    <date format="iso-8601">
        <created>2024-03-01T12:00:00Z</created>
        <modified>2025-06-15T08:30:00Z</modified>
    </date>
    <size>
        <width>25</width>
        <height>25</height>
    </size>
    <grid state="initial">
        <line index="0">
            <item index="0">
                <sprite group="field" name="boulder" state="initial" convertible="1"/>
            </item>
        </line>
    </grid>
</bd-level>
```

Size and indices do not include the steel border. Valid sprite names are `black` (empty space), `boulder`,
`brickwall`, `diamond`, `dirt`, `expandingwall`, `magicwall`, `rockford` and `steelwall`. A file cannot
contain an exit door.

## Architecture

The game is a Java 21 JavaFX application, built with Gradle. It follows a model-view-controller layout.
The code is in `src/main/java/boulderdash`.

- **`models`:** the grid (`LevelModel`), one class per element, `ElementType`, score and diamond count.
- **`views`:** JavaFX windows and panels.
- **`controllers`:** input handling, navigation between windows, movement and physics.
- **`helpers`:** loading, saving and locating levels, audio, error reporting.
- **`exceptions`:** checked exceptions.
- **`utils`:** a small typed `Observer` and `Observable`.
- **`ui`:** opens the win and lose windows and message dialogs, creates buttons.

`Game` is the entry point and launches `BoulderDashApplication`, the JavaFX application, which opens the menu.
`Options` holds the game settings. Images, sounds and bundled levels are
in `src/main/resources`.

### Flow

`NavigationBetweenViewController` switches between menu, game and editor. For a game it creates a
`LevelModel`, which reads the file through `LevelLoadHelper`, and a `GameController` with its `GameView`
and `GameLoop`. Views observe the models and repaint when notified.

### Game loop and threads

A game runs entirely on the JavaFX thread. `GameLoop` uses an `AnimationTimer` and ticks every 25 ms. If it is
late, it makes up for at most two ticks and drops the others, so that the game does not jump ahead. In
each tick it does these, in this order:

- **`RockfordUpdateController`**, every 4th tick (100 ms): applies Rockford's latest move from the keyboard.
- **`BoulderAndDiamondController`**, every 10th tick (250 ms): falling, rolling, pushing, magic and
  expanding walls.
- **`LevelModel`**, every tick: animates the sprites and triggers repainting.

Nothing changes while the game is paused. Once the game is won or lost, the loop waits 8 ticks (200 ms), so
that the final state can be seen, then stops and opens the win or lose window once. **Restart** and
**Menu** stop the loop without a result. The tick counts are in `Options`.

Music and sound effects are played by JavaFX in the background. On Linux, this needs the FFmpeg libraries of the
system.

### Errors

`ErrorReporter` logs errors and shows them in a dialog, including exceptions that nothing else catches.
A level that cannot be loaded raises `LevelLoadException`. Sound failures are only logged.

## Known limitations

- The editor cannot place empty space and cannot make a boulder convertible, so magic walls in a new level
  only make boulders disappear.
- The exit can appear somewhere Rockford cannot reach.
- The windows take the size of the level and cannot be resized, so a very large level does not fit on the screen.
