package boulderdash.helpers;

import boulderdash.Options;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.io.ByteArrayOutputStream;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import boulderdash.models.DirtModel;
import boulderdash.models.DisplayableElementModel;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSOutput;
import org.w3c.dom.ls.LSSerializer;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;


/**
 * Proceeds level save routine
 * Can iterate on internal representation of a map and serialize it to XML
 */
public class LevelSaveHelper {
    private static final System.Logger LOGGER = System.getLogger(LevelSaveHelper.class.getName());
    private final LevelStore levelStore;
    private String levelId;
    private DisplayableElementModel[][] groundGrid;
    private boolean saved;

    /**
     * Saves (overwrites) the given level in the default level store
     *
     * @param levelId    Level identifier
     * @param groundGrid Ground grid
     */
    public LevelSaveHelper(String levelId, DisplayableElementModel[][] groundGrid) throws IOException {
        this(LevelStore.getDefault(), levelId, groundGrid);
    }

    /**
     * Saves the grid as a new level in the default level store
     *
     * @param groundGrid Ground grid
     */
    public LevelSaveHelper(DisplayableElementModel[][] groundGrid) throws IOException {
        this(LevelStore.getDefault(), groundGrid);
    }

    /**
     * Saves the grid as a new level in the given level store
     *
     * @param levelStore Level store
     * @param groundGrid Ground grid
     */
    public LevelSaveHelper(@NotNull LevelStore levelStore, DisplayableElementModel[][] groundGrid) throws IOException {
        this(levelStore, levelStore.nextFreeLevelId(), groundGrid);
    }

    /**
     * Saves (overwrites) the given level in the given level store
     *
     * @param levelStore Level store
     * @param levelId    Level identifier
     * @param groundGrid Ground grid
     */
    public LevelSaveHelper(@NotNull LevelStore levelStore, String levelId, DisplayableElementModel[][] groundGrid) throws IOException {
        this.levelStore = levelStore;
        this.levelId = levelId;
        this.groundGrid = groundGrid;

        if (this.levelId != null) {
            // Let's go.
            saveLevelData();
        }
    }

    /**
     * Gets level storage path
     *
     * @return Level path, with file extension
     */
    private @NotNull Path getLevelPathInDataStore() {
        return levelStore.getUserLevelPath(levelId);
    }

    /**
     * Whether the level was written successfully
     *
     * @return True if the level file was written
     */
    public boolean isSaved() {
        return saved;
    }

    /**
     * Saves the level data into XML storage
     */
    private void saveLevelData() throws IOException {
        DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();

        try {
            DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
            Document document = documentBuilder.newDocument();

            Element bdLevel = document.createElement(LevelFormat.ROOT);
            bdLevel.setAttribute("xmlns", LevelFormat.NAMESPACE);
            document.appendChild(bdLevel);

            // append child elements to root element
            bdLevel.appendChild(nameNode(document));
            bdLevel.appendChild(dateNode(document));
            bdLevel.appendChild(sizeNode(document));
            bdLevel.appendChild(gridNode(document));

            // Write to disk
            writeDocumentToDisk(document);
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("XML parser not available", e);
        }
    }

    /**
     * Writes the level document data to disk. An existing level file is only replaced once the new
     * content has been written completely.
     *
     * @param document Document to be saved
     */
    private void writeDocumentToDisk(Document document) throws IOException {
        Path target = getLevelPathInDataStore();
        Files.createDirectories(target.getParent());

        byte[] content = serialize(document);
        Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.write(temporary, content);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        saved = true;
    }

    /**
     * Converts the level document to XML
     *
     * @param document Document
     * @return UTF-8 encoded XML
     */
    private byte @NotNull [] serialize(Document document) throws IOException {
        DOMImplementationLS impls;
        try {
            impls = (DOMImplementationLS) DOMImplementationRegistry.newInstance().getDOMImplementation("LS");
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            throw new IllegalStateException("XML serializer not available", e);
        }

        ByteArrayOutputStream content = new ByteArrayOutputStream();
        LSOutput domOutput = impls.createLSOutput();
        domOutput.setEncoding(StandardCharsets.UTF_8.name());
        domOutput.setByteStream(content);

        LSSerializer serializer = impls.createLSSerializer();
        if (!serializer.write(document, domOutput)) {
            throw new IOException("Level " + levelId + " could not be converted to XML");
        }
        return content.toByteArray();
    }

    /**
     * Creates the name node
     *
     * @param document Document
     * @return Name node
     */
    private @NotNull Node nameNode(@NotNull Document document) {
        String nameValue;

        nameValue = LevelFormat.DEFAULT_LEVEL_NAME;

        return textNode(document, LevelFormat.NAME, nameValue);
    }

    /**
     * Creates the date node
     *
     * @param document Document
     * @return Date node
     */
    private @NotNull Node dateNode(@NotNull Document document) {
        Instant now = Instant.now();
        // Keep the creation date when overwriting an existing level
        Instant created = readExistingCreatedDate().orElse(now);

        // Create element
        Element dateElement = document.createElement(LevelFormat.DATE);

        dateElement.setAttribute(LevelFormat.DATE_FORMAT, LevelDateHelper.FORMAT_NAME);

        dateElement.appendChild(textNode(document, LevelFormat.CREATED, LevelDateHelper.format(created)));
        dateElement.appendChild(textNode(document, LevelFormat.MODIFIED, LevelDateHelper.format(now)));

        return dateElement;
    }

    /**
     * Reads the creation date of the level file that is about to be overwritten, if any
     *
     * @return Creation date, or empty if there is no such file or it has no valid date
     */
    private @NotNull Optional<Instant> readExistingCreatedDate() {
        File existingFile = getLevelPathInDataStore().toFile();
        if (!existingFile.isFile()) {
            return Optional.empty();
        }

        try {
            Document existing = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(existingFile);
            NodeList createdNodes = existing.getElementsByTagName(LevelFormat.CREATED);
            if (createdNodes.getLength() == 0) {
                return Optional.empty();
            }
            return LevelDateHelper.parse(createdNodes.item(0).getTextContent());
        } catch (ParserConfigurationException | SAXException | IOException e) {
            // the date is optional, and a damaged file must still be overwritable
            LOGGER.log(System.Logger.Level.WARNING, "Creation date of " + existingFile + " could not be read", e);
            return Optional.empty();
        }
    }

    /**
     * Creates the size node
     *
     * @param document Document
     * @return Size node
     */
    private @NotNull Node sizeNode(@NotNull Document document) {
        // Get values
        int widthValue = getGroundGrid().length - 2 * Options.BORDER_SIZE;
        int heightValue = 0;

        if (widthValue > 0) {
            heightValue = getGroundGrid()[0].length - 2 * Options.BORDER_SIZE;
        }

        if (heightValue < 0 || widthValue < 0) {
            heightValue = 0;
            widthValue = 0;
        }

        // Create element
        Element sizeElement = document.createElement(LevelFormat.SIZE);

        sizeElement.appendChild(textNode(document, LevelFormat.WIDTH, String.valueOf(widthValue)));
        sizeElement.appendChild(textNode(document, LevelFormat.HEIGHT, String.valueOf(heightValue)));

        return sizeElement;
    }

    /**
     * Creates the grid node
     *
     * @param document Document
     * @return Grid node
     */
    private @NotNull Node gridNode(@NotNull Document document) {
        Element gridElement = document.createElement(LevelFormat.GRID);
        gridElement.setAttribute(LevelFormat.STATE, LevelFormat.INITIAL_STATE);

        // Iterate in MATRIX:{x}
        if (getGroundGrid().length > 2 * Options.BORDER_SIZE) {
            // XML structure matrix is the inverse of the internal representation (hence the weird loop)
            for (int curLineIndex = Options.BORDER_SIZE; curLineIndex < (getGroundGrid()[0].length - Options.BORDER_SIZE); curLineIndex++) {
                gridElement.appendChild(gridLineNode(document, curLineIndex));
            }
        }

        return gridElement;
    }

    /**
     * Creates the grid line node
     *
     * @param document     Document
     * @param curLineIndex Current line index
     * @return Grid line node
     */
    private @NotNull Node gridLineNode(@NotNull Document document, @NotNull Integer curLineIndex) {
        Element gridLineElement = document.createElement(LevelFormat.LINE);
        gridLineElement.setAttribute(LevelFormat.INDEX, Integer.toString(curLineIndex - Options.BORDER_SIZE));

        // Iterate in MATRIX:X:{y}
        if (getGroundGrid().length > 2 * Options.BORDER_SIZE) {
            // XML structure matrix is the inverse of the internal representation (hence the weird loop)
            for (int curItemIndex = Options.BORDER_SIZE; curItemIndex < (getGroundGrid().length - Options.BORDER_SIZE); curItemIndex++) {
                gridLineElement.appendChild(gridLineItemNode(document, curLineIndex, curItemIndex));
            }
        }

        return gridLineElement;
    }

    /**
     * Creates the grid line item node
     *
     * @param document     Document
     * @param curLineIndex Current line index
     * @param curItemIndex Current line item index
     * @return Grid line item node
     */
    private @NotNull Node gridLineItemNode(@NotNull Document document, @NotNull Integer curLineIndex, @NotNull Integer curItemIndex) {
        Element gridLineItemElement = document.createElement(LevelFormat.ITEM);
        gridLineItemElement.setAttribute(LevelFormat.INDEX, Integer.toString(curItemIndex - Options.BORDER_SIZE));

        gridLineItemElement.appendChild(gridLineItemSpriteNode(document, curLineIndex, curItemIndex));

        return gridLineItemElement;
    }

    /**
     * Creates the grid line sprite item node
     *
     * @param document     Document
     * @param curLineIndex Current line index
     * @param curItemIndex Current line item index
     * @return Grid line item sprite node
     */
    private @NotNull Node gridLineItemSpriteNode(@NotNull Document document, @NotNull Integer curLineIndex, @NotNull Integer curItemIndex) {
        String groupValue, nameValue, stateValue, convertibleValue;

        DisplayableElementModel curGridElement = getGroundGrid()[curItemIndex][curLineIndex];

        // Null?
        if (curGridElement == null) {
            curGridElement = new DirtModel();
        }

        // Retrieve current values
        groupValue = DisplayableElementModel.getGroupName();
        nameValue = curGridElement.getSpriteName();
        stateValue = DisplayableElementModel.getStateValue();
        convertibleValue = curGridElement.isConvertible() ? LevelFormat.CONVERTIBLE_YES : LevelFormat.CONVERTIBLE_NO;

        // Create sprite XML element
        Element gridLineItemSpriteElement = document.createElement(LevelFormat.SPRITE);

        // Sprite attributes
        gridLineItemSpriteElement.setAttribute(LevelFormat.SPRITE_GROUP, groupValue);
        gridLineItemSpriteElement.setAttribute(LevelFormat.SPRITE_NAME, nameValue);
        gridLineItemSpriteElement.setAttribute(LevelFormat.STATE, stateValue);

        if (LevelFormat.CONVERTIBLE_YES.equals(convertibleValue)) {
            gridLineItemSpriteElement.setAttribute(LevelFormat.CONVERTIBLE, convertibleValue);
        }

        return gridLineItemSpriteElement;
    }

    /**
     * Creates a bare text node
     *
     * @param document Document
     * @param name     Element name
     * @param value    Element value
     * @return Text node
     */
    private @NotNull Node textNode(@NotNull Document document, String name, String value) {
        Element node = document.createElement(name);
        node.appendChild(document.createTextNode(value));

        return node;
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
}
