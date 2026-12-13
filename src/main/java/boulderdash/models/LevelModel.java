package boulderdash.models;

import boulderdash.helpers.Sound;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.Options;
import boulderdash.exceptions.LevelConstraintNotRespectedException;
import boulderdash.exceptions.UnknownModelException;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.helpers.LevelLoadHelper;
import boulderdash.helpers.ModelConvertHelper;
import boulderdash.utils.Observable;
import org.jetbrains.annotations.Nullable;

import javafx.scene.image.Image;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Levels are loaded from XML file. The view knows the model, the controller is
 * going to modify the model in function of the game panel. The model notifies
 * the view when there are changes on it.
 */
public class LevelModel extends Observable<String> {

    /**
     * What a level model is used for
     */
    public enum Mode {
        GAME, EDITOR
    }

    private final AudioLoadHelper audioLoadHelper;
    private final RandomGenerator random;
    private DisplayableElementModel[][] groundGrid;
    private int sizeWidth;
    private int sizeHeight;
    private int cursorXPosition;
    private int cursorYPosition;
    private boolean showCursor;
    private CursorModel cursorModel;
    private LevelLoadHelper levelLoadHelper;
    private RockfordModel rockford;
    private GameInformationModel gameInformationModel;
    private int rockfordPositionX, rockfordPositionY;
    private boolean gameRunning;
    private boolean gamePaused;
    // a level has at most one exit door, see spawnExit()
    private boolean exitSpawned;
    // Are we in editor or game mode ?
    private Mode mode;

    /**
     * @param levelName       Level name
     * @param audioLoadHelper Audio load helper
     * @param mode            Instance mode
     * @param random          Decides where the exit appears
     */
    public LevelModel(String levelName, AudioLoadHelper audioLoadHelper, Mode mode, RandomGenerator random) throws LevelLoadException {
        this.audioLoadHelper = audioLoadHelper;
        this.random = random;
        gamePaused = false;
        gameRunning = true;
        this.mode = mode;

        levelLoadHelper = new LevelLoadHelper(levelName);

        groundGrid = levelLoadHelper.getGroundGrid();
        sizeWidth = levelLoadHelper.getWidthSizeValue();
        sizeHeight = levelLoadHelper.getHeightSizeValue();

        cursorModel = new CursorModel();
        gameInformationModel = new GameInformationModel(levelLoadHelper.getDiamondsToCatch());

        createLimits();

        if (this.mode == Mode.GAME) {
            initRockford();
        }
    }

    /**
     * @param levelName       Level name
     * @param audioLoadHelper Audio load helper
     * @param mode            Instance mode
     */
    public LevelModel(String levelName, AudioLoadHelper audioLoadHelper, Mode mode) throws LevelLoadException {
        this(levelName, audioLoadHelper, mode, RandomGenerator.getDefault());
    }

    /**
     * @param levelName       Level name
     * @param audioLoadHelper Audio load helper
     */
    public LevelModel(String levelName, AudioLoadHelper audioLoadHelper) throws LevelLoadException {
        this(levelName, audioLoadHelper, Mode.GAME);
    }

    /**
     * Class constructor (editor mode)
     *
     * @param audioLoadHelper Audio load helper
     */
    public LevelModel(AudioLoadHelper audioLoadHelper) {
        this.audioLoadHelper = audioLoadHelper;
        random = RandomGenerator.getDefault();
        gameRunning = false;
        mode = Mode.EDITOR;

        sizeWidth = Options.EDITOR_LEVEL_SIZE + 2 * Options.BORDER_SIZE;
        sizeHeight = Options.EDITOR_LEVEL_SIZE + 2 * Options.BORDER_SIZE;

        // Generate dirt
        groundGrid = new DisplayableElementModel[sizeWidth][sizeHeight];

        for (int x = 0; x < sizeWidth; x++) {
            for (int y = 0; y < sizeHeight; y++) {
                groundGrid[x][y] = new DirtModel();
            }
        }

        createLimits();
    }

    /**
     * Initializes the Rockford position attributes
     */
    private void initRockford() throws LevelLoadException {
        rockfordPositionX = levelLoadHelper.getRockfordPositionX();
        rockfordPositionY = levelLoadHelper.getRockfordPositionY();
        rockford = levelLoadHelper.getRockfordInstance();
        if (rockford == null) {
            throw new LevelLoadException("Level " + levelLoadHelper.getLevelId() + " has no Rockford");
        }
    }

    /**
     * Creates the limits Puts steel walls all around the game panel
     */
    private void createLimits() {
        int maxWidth = sizeWidth - 1;
        int maxHeight = sizeHeight - 1;

        for (int x = 0; x < sizeWidth; x++) {
            groundGrid[x][0] = new SteelWallModel();
            groundGrid[x][maxHeight] = new SteelWallModel();
        }
        for (int y = 0; y < sizeHeight; y++) {
            groundGrid[0][y] = new SteelWallModel();
            groundGrid[maxWidth][y] = new SteelWallModel();
        }
    }

    public void resetLevelModel() {
        groundGrid = levelLoadHelper.getGroundGrid();
        gameRunning = true;
        exitSpawned = false;
        gameInformationModel.resetInformation();
    }

    /**
     * Updates the horizontal & vertical positions of Rockford in the model
     *
     * @param posX Horizontal position of Rockford
     * @param posY Vertical position of Rockford
     */
    public void updateRockfordPosition(int posX, int posY) {
        rockfordPositionY = posY;
        rockfordPositionX = posX;
    }

    /**
     * Checks whether position is out-of-bounds or not
     *
     * @param posX Horizontal position
     * @param posY Vertical position
     */
    private boolean isOutOfBounds(int posX, int posY) {
        return posX <= 0 || posY <= 0 || posX >= sizeWidth || posY >= sizeHeight;
    }

    /**
     * Plays collision sound
     */
    private void playCollisionSound(int posX, int posY) {
        Sound collisionSound = null;

        if (!rockford.isCollisionDone()) {
            // Out of bounds?
            if (isOutOfBounds(posX, posY)) {
                collisionSound = Sound.TOUCH;
            } else {
                DisplayableElementModel nextElement = groundGrid[posX][posY];
                collisionSound = nextElement.getCollideSound();
            }

            rockford.setCollisionDone(true);
        }

        if (collisionSound != null) {
            audioLoadHelper.playSound(collisionSound);
        }
    }

    /**
     * Gets the horizontal position of Rockford from the model
     *
     * @return Horizontal position of Rockford
     */
    public int getRockfordPositionX() {
        return rockfordPositionX;
    }

    /**
     * @param posX Horizontal position on the grid
     * @param posY Vertical position on the grid
     * @return Whether Rockford can move to this position, as nothing is in the way
     */
    public boolean canRockfordEnter(int posX, int posY) {
        return groundGrid[posX][posY].getPriority() < rockford.getPriority();
    }

    /**
     * Plays a sound if there is a wall at this position
     *
     * @param posX Horizontal position on the grid
     * @param posY Vertical position on the grid
     * @return Whether there is a wall, and the game is neither paused nor over
     */
    public boolean bumpIntoWall(int posX, int posY) {
        boolean bumped = gameRunning && !gamePaused && groundGrid[posX][posY].getCollideSound() == Sound.TOUCH;
        if (bumped) {
            audioLoadHelper.playSound(Sound.TOUCH);
        }
        return bumped;
    }

    /**
     * Sets the new Rockford position
     *
     * @param posX Next horizontal position on the grid
     * @param posY Next vertical position on the grid
     */
    public void setPositionOfRockford(int posX, int posY) {
        int oldX = rockfordPositionX;
        int oldY = rockfordPositionY;

        boolean exitDue = false;
        if (groundGrid[posX][posY].getType() == ElementType.DIAMOND) {
            gameInformationModel.incrementScore();
            gameInformationModel.decrementRemainingDiamonds();
            exitDue = gameInformationModel.getRemainingDiamonds() == 0 && !exitSpawned;
        }
        if (groundGrid[posX][posY].getType() == ElementType.DOOR) {
            gameRunning = false;
        }

        playCollisionSound(posX, posY);

        // Check that we are not out of bound...
        if (!isOutOfBounds(posX, posY)) {
            // Create a new empty model in the old pos of Rockford
            groundGrid[oldX][oldY] = new EmptyModel();

            // Save the x / y pos of Rockford in the levelModel only
            updateRockfordPosition(posX, posY);

            groundGrid[posX][posY] = rockford;
        }

        // only now, so that the move cannot erase the exit or end on it
        if (exitDue) {
            spawnExit();
        }
    }

    /**
     * When there is no more diamonds to catch, spawn an exit door randomly in
     * the game, but not where Rockford is.
     * <p>
     * A level has at most one exit door. A second one is not allowed, also not when
     * further diamonds are collected later, for example ones made by a magic wall.
     */
    private void spawnExit() {
        int x;
        int y;
        do {
            x = Options.BORDER_SIZE + random.nextInt(sizeWidth - 2 * Options.BORDER_SIZE);
            y = Options.BORDER_SIZE + random.nextInt(sizeHeight - 2 * Options.BORDER_SIZE);
        } while (x == rockfordPositionX && y == rockfordPositionY);

        groundGrid[x][y] = new DoorModel();
        exitSpawned = true;
    }

    /**
     * Trigger block change with provided value
     *
     * @param blockValue New value
     */
    public void triggerBlockChange(@Nullable String blockValue) {
        // No block value?
        if (blockValue == null || blockValue.isEmpty()) {
            return;
        }

        // Cancel if Rockford is already in model
        if (ElementType.fromName(blockValue).orElse(null) == ElementType.ROCKFORD && isRockfordInModel()) {
            return;
        }

        // Grab model value
        DisplayableElementModel targetModel;
        int xPos, yPos;

        xPos = cursorXPosition;
        yPos = cursorYPosition;

        try {
            targetModel = ModelConvertHelper.toModel(blockValue, false);

            // Apply new model in place of cursor
            groundGrid[xPos + Options.BORDER_SIZE][yPos + Options.BORDER_SIZE] = targetModel;
            localNotifyObservers();
        } catch (UnknownModelException e) {
            throw new IllegalStateException("Editor offers a block without a model", e);
        }
    }

    /**
     * Gets the vertical position of Rockford from the model
     *
     * @return Vertical position of Rockford
     */
    public int getRockfordPositionY() {
        return rockfordPositionY;
    }

    /**
     * Gets the Rockford object instance
     *
     * @return Rockford object
     */
    public RockfordModel getRockford() {
        return rockford;
    }

    /**
     * Gets the displayable element at given positions
     *
     * @param x Block horizontal position
     * @param y Block vertical position
     * @return Displayable element at given positions
     */
    public DisplayableElementModel getDisplayableElement(int x, int y) {
        return groundGrid[x][y];
    }

    /**
     * Gets the image at given positions
     *
     * @param x Block horizontal position
     * @param y Block vertical position
     * @return Image at given positions
     */
    public Image getImage(int x, int y) {
        DisplayableElementModel elementModel = getDisplayableElement(x, y);

        return Objects.requireNonNullElseGet(elementModel, DirtModel::new).getSprite();

    }

    /**
     * Gets the cursor image
     *
     * @return Cursor image
     */
    public Image getCursorImage() {

        if (cursorModel == null) {
            cursorModel = new CursorModel();
        }

        return cursorModel.getSprite();
    }

    /**
     * Return whether rockford is in model or not
     * Notice: not optimized, be careful
     *
     * @return Whether rockford is in model or not
     */
    public boolean isRockfordInModel() {
        boolean isInModel = false;

        // Iterate and catch it!
        for (int x = 0; x < sizeWidth && !isInModel; x++) {
            for (int y = 0; y < sizeHeight && !isInModel; y++) {
                if (groundGrid[x][y] != null && groundGrid[x][y].getType() == ElementType.ROCKFORD) {
                    isInModel = true;
                    break;
                }
            }
        }

        return isInModel;
    }

    /**
     * Returns number of diamonds
     *
     * @return Number of diamonds
     */
    public int countDiamonds() {
        int numberOfDiamonds = 0;

        // Iterate and catch it!
        for (int x = 0; x < sizeWidth; x++) {
            for (int y = 0; y < sizeHeight; y++) {
                if (groundGrid[x][y] != null && groundGrid[x][y].getType() == ElementType.DIAMOND) {
                    numberOfDiamonds += 1;
                }
            }
        }

        return numberOfDiamonds;
    }

    /**
     * Returns whether constraints on model are respected or not
     */
    public void checkConstraints() throws LevelConstraintNotRespectedException {
        // Diamonds number?
        if (countDiamonds() < Options.MIN_DIAMONDS) {
            throw new LevelConstraintNotRespectedException("Add at least " + Options.MIN_DIAMONDS + " diamonds!");
        }

        // Rockford in model?
        if (!isRockfordInModel()) {
            throw new LevelConstraintNotRespectedException("Add Rockford on the map!");
        }
    }

    /**
     * Gets the level horizontal size
     *
     * @return Horizontal size
     */
    public int getSizeWidth() {
        return sizeWidth;
    }

    /**
     * Sets the level horizontal size
     *
     * @param sizeWidth Horizontal size
     */
    public void setSizeWidth(int sizeWidth) {
        this.sizeWidth = sizeWidth;
    }

    /**
     * Gets the level vertical size
     *
     * @return Vertical size
     */
    public int getSizeHeight() {
        return sizeHeight;
    }

    /**
     * Sets the level vertical size
     */
    public void setSizeHeight(int sizeHeight) {
        this.sizeHeight = sizeHeight;
    }

    /**
     * Gets the ground level model
     *
     * @return Ground level model
     */
    public DisplayableElementModel[][] getGroundLevelModel() {
        return groundGrid;
    }

    /**
     * Notify observers about a model change
     */
    private void localNotifyObservers() {
        notifyObservers("");
    }

    /**
     * Advances the animation of all sprites, then notifies the observers once.
     */
    public void animateSprites() {
        long time = System.currentTimeMillis();
        for (int x = 0; x < sizeWidth; x++) {
            for (int y = 0; y < sizeHeight; y++) {
                if (groundGrid[x][y] == null) {
                    groundGrid[x][y] = new DirtModel();
                }
                groundGrid[x][y].update(time);
            }
        }
        localNotifyObservers();
    }

    /**
     * Increments the user score
     */
    public void incrementScore() {
        gameInformationModel.incrementScore();
    }

    /**
     * Gets the associated level load helper
     *
     * @return Level load helper
     */
    public LevelLoadHelper getLevelLoadHelper() {
        return levelLoadHelper;
    }

    /**
     * Gets the cursor position X value
     *
     * @return Cursor position X value
     */
    public int getCursorXPosition() {
        return cursorXPosition;
    }

    /**
     * Gets the cursor position Y value
     *
     * @return Cursor position Y value
     */
    public int getCursorYPosition() {
        return cursorYPosition;
    }

    /**
     * Increments the cursor position X value
     */
    public void incrementCursorXPosition() {
        if (cursorXPosition < (sizeWidth - 1 - 2 * Options.BORDER_SIZE)) {
            cursorXPosition = cursorXPosition + 1;
        }

        localNotifyObservers();
    }

    /**
     * Decrements the cursor position X value
     */
    public void decrementCursorXPosition() {
        if (cursorXPosition > 0) {
            cursorXPosition = cursorXPosition - 1;
        }

        localNotifyObservers();
    }

    /**
     * Increments the cursor position Y value
     */
    public void incrementCursorYPosition() {
        if (cursorYPosition < (sizeHeight - 1 - 2 * Options.BORDER_SIZE)) {
            cursorYPosition = cursorYPosition + 1;
        }

        localNotifyObservers();
    }

    /**
     * Decrements the cursor position Y value
     */
    public void decrementCursorYPosition() {
        if (cursorYPosition > 0) {
            cursorYPosition = cursorYPosition - 1;
        }

        localNotifyObservers();
    }

    /**
     * tells if the game is running
     *
     * @return whether the game is running or not
     */
    public boolean isGameRunning() {
        return gameRunning;
    }

    /**
     * Ends a game that is being left. Unlike {@link #setGameRunning(boolean)} it does not notify the views.
     */
    public void stop() {
        gameRunning = false;
    }

    /**
     * sets the game to a defined state
     *
     * @param gameRunning Whether game is running or not
     */
    public void setGameRunning(boolean gameRunning) {
        this.gameRunning = gameRunning;
        localNotifyObservers();
    }

    /**
     * Gets whether cursor is to be shown or not
     *
     * @return whether cursor needs to be shown or not
     */
    public boolean getShowCursor() {
        return showCursor;
    }

    /**
     * Sets whether cursor is to be shown or not
     *
     * @param showCursor whether cursor needs to be shown or not
     */
    public void setShowCursor(boolean showCursor) {
        this.showCursor = showCursor;
    }

    /**
     * When a boulder is falling on Rockford there is an explosion around him
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void explodeGround(int x, int y) {
        groundGrid[x][y] = new EmptyModel();
        groundGrid[x + 1][y] = new EmptyModel();
        groundGrid[x - 1][y] = new EmptyModel();
        groundGrid[x][y + 1] = new EmptyModel();
        groundGrid[x + 1][y + 1] = new EmptyModel();
        groundGrid[x - 1][y + 1] = new EmptyModel();
        groundGrid[x][y - 1] = new EmptyModel();
        groundGrid[x + 1][y - 1] = new EmptyModel();
        groundGrid[x - 1][y - 1] = new EmptyModel();
        rockford.setHasExploded(true);
        localNotifyObservers();
    }

    /**
     * Makes the DisplayableElement[x][y] fall one box down
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void makeThisDisplayableElementFall(int x, int y) {
        groundGrid[x][y].setFalling(true);
        groundGrid[x][y + 1] = groundGrid[x][y];
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Makes the BoulderModel[x][y] slide left
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void makeThisBoulderSlideLeft(int x, int y) {
        groundGrid[x][y].setFalling(true);
        groundGrid[x - 1][y + 1] = groundGrid[x][y];
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Makes the BoulderModel[x][y] slide right
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void makeThisBoulderSlideRight(int x, int y) {
        groundGrid[x][y].setFalling(true);
        groundGrid[x + 1][y + 1] = groundGrid[x][y];
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Makes the BoulderModel[x][y] transform into a diamond
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void transformThisBoulderIntoADiamond(int x, int y) {
        groundGrid[x][y + 2] = new DiamondModel();
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Makes the BoulderModel[x][y] moving to right
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void moveThisBoulderToRight(int x, int y) {
        groundGrid[x + 1][y] = groundGrid[x][y];
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Makes the BoulderModel[x][y] moving to left
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void moveThisBoulderToLeft(int x, int y) {
        groundGrid[x - 1][y] = groundGrid[x][y];
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * Deletes the BoulderModel[x][y]
     *
     * @param x Object horizontal position
     * @param y Object vertical position
     */
    public void deleteThisBoulder(int x, int y) {
        groundGrid[x][y] = new EmptyModel();
    }

    /**
     * @return game information like score, remaining Diamonds etc
     */
    public GameInformationModel getGameInformationModel() {
        return gameInformationModel;
    }

    /**
     * Explode the brick wall
     */
    public void explodeThisBrickWall(int x, int y) {
        groundGrid[x][y] = new EmptyModel();
        groundGrid[x][y + 1] = new EmptyModel();
    }

    /**
     * Expand the ExpandingWallModel to left
     */
    public void expandThisWallToLeft(int x, int y) {
        groundGrid[x - 1][y] = new ExpandingWallModel();
    }

    /**
     * Expand the ExpandingWallModel to right
     */
    public void expandThisWallToRight(int x, int y) {
        groundGrid[x + 1][y] = new ExpandingWallModel();
    }

    /**
     * Get the gamePaused variable
     *
     * @return gamePaused
     */
    public boolean getGamePaused() {
        return gamePaused;
    }

    /**
     * Set the gamePaused variable
     */
    public void setGamePaused(boolean gamePaused) {
        this.gamePaused = gamePaused;
    }

    /**
     * Get the mode where this levelModel is used
     *
     * @return mode
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Set the mode where this levelModel is used
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

}