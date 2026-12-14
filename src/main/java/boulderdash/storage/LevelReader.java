package boulderdash.storage;

import boulderdash.model.Element;
import boulderdash.model.ElementType;
import boulderdash.model.Level;
import boulderdash.model.Position;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.OptionalInt;

/**
 * Converts the XML of a level file to a level.
 */
final class LevelReader {
    private static final String ROOT = "/" + LevelFormat.ROOT + "/";
    private static final String SIZE = ROOT + LevelFormat.SIZE + "/";
    private static final String RULES = ROOT + LevelFormat.RULES + "/";
    private static final String SPRITES = ROOT + LevelFormat.GRID
            + "[@" + LevelFormat.STATE + "='" + LevelFormat.INITIAL_STATE + "']/"
            + LevelFormat.LINE + "/" + LevelFormat.ITEM + "/" + LevelFormat.SPRITE + "[1]";

    private LevelReader() {
    }

    /**
     * @param content XML
     * @return Level. Cells that the file does not contain are dirt.
     * @throws LevelLoadException if the content is invalid
     */
    static @NotNull Level read(@NotNull InputStream content) throws IOException, LevelLoadException {
        XPath xpath = XPathFactory.newInstance().newXPath();
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(content);
            Level level = createLevel(document, xpath);
            level.setDiamondQuota(readOptionalNumber(document, xpath, RULES + LevelFormat.DIAMOND_QUOTA));
            level.setTimeLimit(readOptionalNumber(document, xpath, RULES + LevelFormat.TIME_LIMIT));
            readSprites((NodeList) xpath.evaluate(SPRITES, document, XPathConstants.NODESET), level);
            return level;
        } catch (SAXException | IllegalArgumentException e) {
            throw new LevelLoadException("The level file is invalid", e);
        } catch (ParserConfigurationException | XPathExpressionException e) {
            throw new IllegalStateException("XML parser not available", e);
        }
    }

    private static Level createLevel(Document document, XPath xpath) throws XPathExpressionException {
        String name = xpath.evaluate(ROOT + LevelFormat.NAME, document);
        String created = xpath.evaluate(ROOT + LevelFormat.DATE + "/" + LevelFormat.CREATED, document);
        return new Level(
                Integer.parseInt(xpath.evaluate(SIZE + LevelFormat.WIDTH, document).strip()),
                Integer.parseInt(xpath.evaluate(SIZE + LevelFormat.HEIGHT, document).strip()),
                name.isBlank() ? Level.DEFAULT_NAME : name,
                LevelDates.parse(created).orElse(null));
    }

    /**
     * @return Number, empty if the file does not contain the element
     * @throws NumberFormatException if the element does not contain a whole number
     */
    private static OptionalInt readOptionalNumber(Document document, XPath xpath, String path)
            throws XPathExpressionException {
        Node node = (Node) xpath.evaluate(path, document, XPathConstants.NODE);
        return node == null ? OptionalInt.empty() : OptionalInt.of(Integer.parseInt(node.getTextContent().strip()));
    }

    private static void readSprites(NodeList sprites, Level level) throws LevelLoadException {
        for (int i = 0; i < sprites.getLength(); i++) {
            org.w3c.dom.Element sprite = (org.w3c.dom.Element) sprites.item(i);
            String name = sprite.getAttribute(LevelFormat.SPRITE_NAME);
            if (name.isEmpty()) {
                continue;
            }

            ElementType type = ElementType.fromId(name)
                    // only created by the game itself
                    .filter(t -> t != ElementType.DOOR)
                    .orElseThrow(() -> new LevelLoadException("Unknown element in the level file > " + name));
            boolean convertible = LevelFormat.CONVERTIBLE_YES.equals(sprite.getAttribute(LevelFormat.CONVERTIBLE));

            org.w3c.dom.Element item = (org.w3c.dom.Element) sprite.getParentNode();
            org.w3c.dom.Element line = (org.w3c.dom.Element) item.getParentNode();
            level.set(new Position(readIndex(item), readIndex(line)), new Element(type, convertible));
        }
    }

    private static int readIndex(org.w3c.dom.Element element) {
        return Integer.parseInt(element.getAttribute(LevelFormat.INDEX)) + Level.BORDER;
    }
}
