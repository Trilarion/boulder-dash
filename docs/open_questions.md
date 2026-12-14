# Open questions

Ideas that are not decided yet, with the questions to answer before they can be implemented. Remove an entry when it is
done or rejected. How the game works today is described in [overview.md](overview.md).

Some of the ideas come from screenshots of the NES version of Boulder Dash. They were in the directory `specs`, which
has been removed but is still in the git history.

## Gameplay

### Enemies

Sprites for the firefly, the butterfly and the amoeba are in `src/main/resources/drawable/field`, but the game does not
use them. Enemies would change the gameplay more than any other idea here.

- How do they move or grow, and how fast?
- What happens when they touch Rockford, and when something falls on them?
- Does the editor offer them from the start?

### Score

The score only counts diamonds. The NES version has a score apart from the number of diamonds. With a time limit, the
seconds left could give a bonus.

- How many points are there for a diamond, for one beyond the quota and for each second left?
- Is there a best score per level, and where is it shown?

### Quotas and time limits of the bundled levels

Levels can have a diamond quota and a time limit, but none of the bundled levels uses them.

- Which levels get them, and with which values? This needs playtesting. Level 04 is the first candidate for a quota: in
  7 of its 8 recorded games, the automatic player ended with 7 of 10 diamonds.
- A changed quota or a time limit can change the recordings of `GameReplayTest`, which then have to be replaced.

## Levels and menu

### Level progress

The NES version shows its levels as paths on a world map. Here, the menu could mark completed levels, and the result
window could offer the next level after a win.

- Where is the progress stored? A file next to the saved levels is one option.
- Are later levels locked until the ones before are completed, or only marked?
- What happens to the progress when a level is changed or deleted in the editor?

### Level names

Level files contain a name, but all bundled levels are called "Unknown Level Name", and the name is shown nowhere.

- What are the five bundled levels called?
- Where is the name shown: in the menu, in the game or in both?
- Does the editor get a field for it?

## Display

### Scrolling view

The NES version shows only a part of the cave. A view that follows Rockford would allow levels that are larger than the
screen.

- Are larger levels wanted at all? All bundled and new levels have 25×25 cells, which fit.
- Does the editor scroll too, and can it then create levels of other sizes?

### Compact status display

The NES version shows icons with numbers for the diamonds and the time, instead of lines of text.

- Is it worth it? It only changes the look. The diamond sprite could be reused, a clock would have to be drawn.

## Editor

### Empty space and convertible boulders

The editor cannot place empty space and cannot make a boulder convertible. Magic walls in a new level therefore only
make boulders disappear.

- Is a convertible boulder a separate entry in the list of elements, or an option of the boulder?
- How does the editor show which boulders are convertible? They look the same in the game.
