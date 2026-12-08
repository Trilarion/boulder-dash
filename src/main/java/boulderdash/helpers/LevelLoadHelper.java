package boulderdash.helpers;

import boulderdash.Options;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.exceptions.UnknownModelException;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.RockfordModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.Optional;

/**
 * Proceeds level load routine
 * Can deserialize level data from storage, and format it to internal representation
 * to be used as a data factory from level model classes
 */
public class LevelLoadHelper {
    private static final String ROOT_PATH = "/" + LevelFormat.ROOT + "/";
    private static final String GRID_LINE_PATH = ROOT_PATH + LevelFormat.GRID
            + "[@" + LevelFormat.STATE + "='" + LevelFormat.INITIAL_STATE + "']/" + LevelFormat.LINE;
    private String levelId;
    private Document levelDOM;
    private XPath xpathBuilder;
    // Parsed values
    private String nameValue;
    private @Nullable Instant dateCreatedValue;
    private @Nullable Instant dateModifiedValue;
    private int widthSizeValue;
    private int heightSizeValue;
    private RockfordModel rockfordInstance;
    private int rockfordPositionX;
    private int rockfordPositionY;

    private int diamondsToCatch;

    private DisplayableElementModel[][] groundGrid;

    /**
     * @param levelId Level identifier
     */
    public LevelLoadHelper(String levelId) throws LevelLoadException {
        this(LevelStore.getDefault(), levelId);
    }

    /**
     * @param levelStore Level store to load from
     * @param levelId    Level identifier
     */
    public LevelLoadHelper(@NotNull LevelStore levelStore, String levelId) throws LevelLoadException {
        this.levelId = levelId;
        diamondsToCatch = 0;

        if (this.levelId != null) {
            // Let's go.
            loadLevelData(levelStore);
        }
    }

    /**
     * Loads the level data into instance data space
     */
    private void loadLevelData(@NotNull LevelStore levelStore) throws LevelLoadException {
        xpathBuilder = XPathFactory.newInstance().newXPath();

        try (InputStream levelData = levelStore.openLevel(levelId)) {
            if (levelData == null) {
                throw new LevelLoadException("Level not found > " + levelId);
            }

            // Parse & process level data
            parseLevelData(levelData);
            processLevelData();
        } catch (IOException | SAXException | UnknownModelException | NumberFormatException | IndexOutOfBoundsException e) {
            throw new LevelLoadException("Level " + levelId + " could not be loaded", e);
        }
    }

    /**
     * Parses the level data for the given file
     * Handles the task of reading and storing the parsed DOM
     *
     * @param pathToLevelData FS path to the level data
     */
    private void parseLevelData(InputStream pathToLevelData) throws IOException, SAXException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();

        try {
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

            // Parse data in level file
            levelDOM = documentBuilder.parse(pathToLevelData);
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("XML parser not available", e);
        }
    }

    /**
     * Processes the parsed level data
     */
    private void processLevelData() throws UnknownModelException, LevelLoadException {
        // Parse elements from structure
        try {
            processNameElement();
            processDateElement();
            processSizeElement();
            processGridElement();
        } catch (XPathExpressionException e) {
            throw new IllegalStateException("Invalid XPath expression", e);
        }
    }

    /**
     * Processes the 'name' element
     */
    private void processNameElement() throws XPathExpressionException {
        // Returns level name value
        nameValue = xpathBuilder.compile(ROOT_PATH + LevelFormat.NAME).evaluate(levelDOM);
    }

    /**
     * Processes the optional 'date' element. Missing or invalid dates are treated as unknown.
     */
    private void processDateElement() throws XPathExpressionException {
        dateCreatedValue = LevelDateHelper.parse(xpathBuilder.compile(ROOT_PATH + LevelFormat.DATE + "/" + LevelFormat.CREATED).evaluate(levelDOM)).orElse(null);
        dateModifiedValue = LevelDateHelper.parse(xpathBuilder.compile(ROOT_PATH + LevelFormat.DATE + "/" + LevelFormat.MODIFIED).evaluate(levelDOM)).orElse(null);
    }

    /**
     * Processes the 'size' element
     */
    private void processSizeElement() throws XPathExpressionException, LevelLoadException {
        // Returns level width value
        widthSizeValue = Integer.parseInt(xpathBuilder.compile(ROOT_PATH + LevelFormat.SIZE + "/" + LevelFormat.WIDTH).evaluate(levelDOM));
        widthSizeValue += 2 * Options.BORDER_SIZE;

        // Returns level height value
        heightSizeValue = Integer.parseInt(xpathBuilder.compile(ROOT_PATH + LevelFormat.SIZE + "/" + LevelFormat.HEIGHT).evaluate(levelDOM));
        heightSizeValue += 2 * Options.BORDER_SIZE;

        if (widthSizeValue <= 2 * Options.BORDER_SIZE || heightSizeValue <= 2 * Options.BORDER_SIZE) {
            throw new LevelLoadException("Level " + levelId + " has an invalid size");
        }
    }

    /**
     * Processes the 'grid' element
     */
    private void processGridElement() throws XPathExpressionException, UnknownModelException {
        // Initialize the grid
        groundGrid = new DisplayableElementModel[widthSizeValue][heightSizeValue];

        // Populate the grid
        NodeList lineNode = (NodeList) xpathBuilder.compile(GRID_LINE_PATH).evaluate(levelDOM, XPathConstants.NODESET);

        // Parse lines
        for (int y = 0; y < lineNode.getLength(); y++) {
            Node currentLineNode = lineNode.item(y);

            // Current line
            if (currentLineNode.getNodeType() == Node.ELEMENT_NODE) {
                Element currentLineElement = (Element) currentLineNode;
                int lineIndex = Integer.parseInt(currentLineElement.getAttribute(LevelFormat.INDEX));

                NodeList rowNode = currentLineNode.getChildNodes();

                for (int x = 0; x < rowNode.getLength(); x++) {
                    Node currentRowNode = rowNode.item(x);

                    // Current row
                    if (currentRowNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element currentRowElement = (Element) currentRowNode;
                        int rowIndex = Integer.parseInt(currentRowElement.getAttribute(LevelFormat.INDEX));

                        NodeList spriteNode = currentRowElement.getElementsByTagName(LevelFormat.SPRITE);

                        if (spriteNode.getLength() > 0) {
                            Node currentSpriteNode = spriteNode.item(0);

                            if (currentSpriteNode.getNodeType() == Node.ELEMENT_NODE) {
                                Element currentSpriteElement = (Element) currentSpriteNode;
                                String currentSpriteName = currentSpriteElement.getAttribute(LevelFormat.SPRITE_NAME);
                                String currentSpriteConvertibleValue = currentSpriteElement.getAttribute(LevelFormat.CONVERTIBLE);
                                boolean currentSpriteConvertible = false;

                                // No name? Continue.
                                if (currentSpriteName == null || currentSpriteName.isEmpty()) {
                                    continue;
                                }

                                if (LevelFormat.CONVERTIBLE_YES.equals(currentSpriteConvertibleValue)) {
                                    currentSpriteConvertible = true;
                                }

                                // Process positions
                                int pX = rowIndex + Options.BORDER_SIZE;
                                int pY = lineIndex + Options.BORDER_SIZE;

                                groundGrid[pX][pY] = constructGridElement(currentSpriteName, pX, pY, currentSpriteConvertible);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Constructs the grid element
     *
     * @param spriteName Sprite name
     * @param rowIndex   Position in row (horizontal axis)
     * @param lineIndex  Position in line (vertical axis)
     */
    private DisplayableElementModel constructGridElement(@NotNull String spriteName, int rowIndex, int lineIndex, boolean convertible) throws UnknownModelException {
        DisplayableElementModel element = ModelConvertHelper.toModel(spriteName, convertible);

        // Custom actions?
        switch (element.getType()) {
            case DIAMOND:
                diamondsToCatch += 1;
                break;

            case ROCKFORD:
                rockfordPositionX = rowIndex;
                rockfordPositionY = lineIndex;
                rockfordInstance = (RockfordModel) element;
                break;

            default:
                break;
        }

        return element;
    }

    /**
     * Gets the level identifier
     *
     * @return Level identifier
     */
    public String getLevelId() {
        return levelId;
    }

    /**
     * Sets the level identifier
     *
     * @param levelId Level identifier
     */
    private void setLevelId(String levelId) {
        this.levelId = levelId;
    }

    /**
     * Gets the name value
     *
     * @return Name value
     */
    public String getNameValue() {
        return nameValue;
    }

    /**
     * Sets the name value
     *
     * @param nameValue Name value
     */
    private void setNameValue(String nameValue) {
        this.nameValue = nameValue;
    }

    /**
     * Gets the creation date value
     *
     * @return Creation date, or empty if unknown
     */
    public @NotNull Optional<Instant> getDateCreatedValue() {
        return Optional.ofNullable(dateCreatedValue);
    }

    /**
     * Gets the modified date value
     *
     * @return Modified date, or empty if unknown
     */
    public @NotNull Optional<Instant> getDateModifiedValue() {
        return Optional.ofNullable(dateModifiedValue);
    }

    /**
     * Gets the width size value
     *
     * @return Width size value
     */
    public int getWidthSizeValue() {
        return widthSizeValue;
    }

    /**
     * Sets the width size value
     *
     * @param widthSizeValue Width size value
     */
    private void setWidthSizeValue(int widthSizeValue) {
        this.widthSizeValue = widthSizeValue;
    }

    /**
     * Gets the height size value
     *
     * @return Height size value
     */
    public int getHeightSizeValue() {
        return heightSizeValue;
    }

    /**
     * Sets the eight size value
     *
     * @param heightSizeValue Height size value
     */
    private void setHeightSizeValue(int heightSizeValue) {
        this.heightSizeValue = heightSizeValue;
    }

    /**
     * Gets the horizontal position of the Rockford element
     *
     * @return Horizontal position of the Rockford element
     */
    public int getRockfordPositionX() {
        return rockfordPositionX;
    }

    /**
     * Sets the horizontal position of the Rockford element
     *
     * @param x Horizontal position of the Rockford element
     */
    public void setRockfordPositionX(int x) {
        rockfordPositionX = x;
    }

    /**
     * Gets the vertical position of the Rockford element
     *
     * @return Vertical position of the Rockford element
     */
    public int getRockfordPositionY() {
        return rockfordPositionY;
    }

    /**
     * Sets the vertical position of the Rockford element
     *
     * @param y Vertical position of the Rockford element
     */
    public void setRockfordPositionY(int y) {
        rockfordPositionY = y;
    }

    /**
     * Gets the instance of Rockford
     *
     * @return Rockford instance
     */
    public RockfordModel getRockfordInstance() {
        return rockfordInstance;
    }

    /**
     * Sets the instance of Rockford
     *
     * @param rockfordInstance Rockford instance
     */
    public void setRockfordInstance(RockfordModel rockfordInstance) {
        this.rockfordInstance = rockfordInstance;
    }

    /**
     * Gets the ground grid
     *
     * @return Ground grid
     */
    public DisplayableElementModel[][] getGroundGrid() {
        return groundGrid;
    }

    /**
     * Sets the ground grid
     *
     * @param groundGrid Ground grid
     */
    private void setGroundGrid(DisplayableElementModel[][] groundGrid) {
        this.groundGrid = groundGrid;
    }

    /**
     * Gets the number of Diamonds to catch
     *
     * @return number of Diamonds to catch
     */
    public int getDiamondsToCatch() {
        return diamondsToCatch;
    }

    /**
     * Sets the number of Diamonds to catch
     */
    public void setDiamondsToCatch(int diamondsToCatch) {
        this.diamondsToCatch = diamondsToCatch;
    }
}
