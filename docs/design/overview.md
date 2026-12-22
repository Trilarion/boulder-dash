# Overview

This document describes the rules of the game, how its mechanics work and how the code is organised.

## Rules

You steer Rockford through a cave. Collect the diamonds, then leave through the exit door.

- **Diamonds:** a level can set how many diamonds you have to collect. If it does not, it is as many as the level
  started with. The score counts every diamond you collect.
- **Exit:** a level has at most **one exit door**. It appears once you have collected enough diamonds.
  A second exit is not allowed, so collecting further diamonds, for example ones made by a magic wall,
  does not add another one.
- **Winning:** walk into the exit door.
- **Losing:** a falling boulder or diamond hits Rockford. If the level has a time limit, you
  also lose when the time is up, but not if you reach the exit at the last moment. The time stands still while the
  game is paused. There are no lives.

### Controls

- **Arrow keys:** move Rockford, or push a boulder sideways.
- **Pause:** pause or resume. "Paused" is shown on the level meanwhile.
- **Restart:** load the level again.
- **Help:** pause and open the user manual.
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
3. **Hit Rockford** if it is falling and he is below. The surrounding 3×3 cells explode, except for the
   steel wall around the level, and the game is lost.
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
- **Diamonds needed** and **Time limit** (in seconds) are optional. If they are empty, all diamonds are needed and
  there is no limit. More diamonds than the level can supply are refused when saving: these are its diamonds and, if it
  has a magic wall, its convertible boulders.
- Enter in one of these fields, or a click on the level, gives the keyboard back to the level.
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
    <rules>
        <diamonds>6</diamonds>
        <time>120</time>
    </rules>
    <grid state="initial">
        <line index="0">
            <item index="0">
                <sprite group="field" name="boulder" state="initial" convertible="1"/>
            </item>
        </line>
    </grid>
</bd-level>
```

`rules` and each value in it are optional: the number of diamonds to collect and the time limit in seconds, both whole
numbers of at least 1.

Size and indices do not include the steel border. Valid sprite names are `black` (empty space), `boulder`,
`brickwall`, `diamond`, `dirt`, `expandingwall`, `magicwall`, `rockford` and `steelwall`. A file cannot
contain an exit door.

## User manual

The user manual is written in Markdown in `docs/manual`. `docs/manual/build.py` converts it to HTML with Sphinx and puts
the result into `src/main/resources/manual`. The result is committed, so that the game can be built without Python.

The help window shows it, without scripts. The menu opens the contents, a game the page about playing and the editor the
page about the editor (`HelpPage`). There is only one help window. Opening it during a game pauses the game.

## Architecture

The game is a Java 21 JavaFX application, built with Gradle. It follows the model-view-viewmodel pattern.
The code is in `src/main/java/boulderdash`.

- **`model`:** levels, the rules of the game and the changes the editor makes. Uses neither JavaFX nor any
  other package of the game.
- **`storage`:** loads and saves levels. Uses only `model`.
- **`client.viewmodel`:** state and actions of the menu, a game and the editor. Uses JavaFX only for properties and
  observable lists, so that it can be tested without windows.
- **`client.view`:** the windows. They contain layout, keys and drawing, and only know their view model and the
  model.
- **`client.service`:** audio, dialogs, navigation and the game timer. The view models only use the interfaces
  `AudioService`, `DialogService` and `Navigator`.
- **`app`:** starts the application and connects everything.

`ArchitectureTest` checks these dependencies. Images, sounds and bundled levels are in `src/main/resources`.

### Module and packaging

The game is a single Java module, `boulderdash`, see `module-info.java`. It only exports `app`, and only to JavaFX, which
creates the application class.

The Gradle task `packageApp` uses `jpackage` to create an application that contains a Java runtime with only the modules
the game needs. Players do not need an installed Java. A library can only be added if it is a module with a module
descriptor, as others are not accepted for the runtime.

### Model

- **`Level`:** the grid, with a steel wall around it, name and creation date. Every cell contains an `Element`.
- **`ElementType`:** the kinds of elements and their fixed properties, for example whether Rockford can enter them.
- **`Game`:** a game on a level with all the rules. It reports what happens as a `GameEvent`.
- **`LevelEditor`:** cursor and placement of elements, and what a level needs to be saved.

### Flow

`Main` is the entry point and launches `BoulderDashApplication`, the JavaFX application. It creates the services and
the `WindowNavigator`, which opens the menu.

`WindowNavigator` implements `Navigator`. It creates the windows with their view models, and replaces the menu, a
game and the editor by each other. The menu and the help window exist only once, the others are created every time.

A view calls methods of its view model when the user does something, and observes its properties. The grid is not
observed cell by cell: the view model increases a revision number when something has changed, and the view then draws
the whole level.

### Game loop and threads

A game runs entirely on the JavaFX thread. `GameTimer` uses an `AnimationTimer` and ticks every 25 ms while the game
window is open. `TickSchedule` decides when ticks are due, without using JavaFX. If it is late, it makes up for at most
two ticks and drops the others, so that the game does not jump ahead. In each tick, `Game` does these, in this order:

- Every 4th tick (100 ms): the latest move of Rockford. It is dropped if something has moved into the way since the
  key was pressed.
- Every 10th tick (250 ms): a round of falling, rolling, pushing, magic and expanding walls.
- Last, the time limit. The time is counted in ticks, 40 per second (`Game.TICKS_PER_SECOND`).

Then the level is drawn. `Sprites` picks the frame of an animation from the number of ticks, so that no element stores
its own state for this.

Nothing changes while the game is paused. Once the game is won or lost, `Game` waits 8 ticks (200 ms), so that the
final state can be seen, then reports the result once, which opens the result window.
It tells whether the game was won, Rockford was hit or the time was up (`GameResult`).

Music and sound effects are played by JavaFX in the background. On Linux, this needs the FFmpeg libraries of the
system.

### Errors

`ErrorReporter` logs errors and shows them in a dialog, including exceptions that nothing else catches.
A level that cannot be loaded raises `LevelLoadException`, one that cannot be played or saved `InvalidLevelException`.
Sound failures are only logged.

### Tests of the rules

`GameRulesTest` checks each rule on a small level drawn as text. `GameReplayTest` plays the bundled levels with an
automatic player and compares the games with the recordings in `src/test/resources/replay`. After an intended change
of the rules, copy the new recordings there from `build/replay`.

## Known limitations

Ideas for some of these and for new features are in [open_questions.md](open_questions.md).

- The editor cannot place empty space and cannot make a boulder convertible, so magic walls in a new level
  only make boulders disappear.
- The exit can appear somewhere Rockford cannot reach.
- The windows take the size of the level and cannot be resized, so a very large level does not fit on the screen.
