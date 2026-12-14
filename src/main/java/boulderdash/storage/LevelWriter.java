package boulderdash.storage;

import boulderdash.model.Element;
import boulderdash.model.Level;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSOutput;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Converts a level to the XML of a level file.
 */
final class LevelWriter {

    private LevelWriter() {
    }

    /**
     * @param level Level
     * @param now   Time of modification, and of creation if the level does not have one
     * @return UTF-8 encoded XML
     */
    static byte @NotNull [] write(@NotNull Level level, @NotNull Instant now) throws IOException {
        Document document;
        try {
            document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("XML parser not available", e);
        }

        org.w3c.dom.Element root = append(document, LevelFormat.ROOT);
        root.setAttribute("xmlns", LevelFormat.NAMESPACE);
        append(root, LevelFormat.NAME).setTextContent(level.getName());

        org.w3c.dom.Element date = append(root, LevelFormat.DATE);
        date.setAttribute(LevelFormat.DATE_FORMAT, LevelDates.FORMAT_NAME);
        append(date, LevelFormat.CREATED).setTextContent(LevelDates.format(level.getCreated().orElse(now)));
        append(date, LevelFormat.MODIFIED).setTextContent(LevelDates.format(now));

        int width = level.getWidth() - 2 * Level.BORDER;
        int height = level.getHeight() - 2 * Level.BORDER;
        org.w3c.dom.Element size = append(root, LevelFormat.SIZE);
        append(size, LevelFormat.WIDTH).setTextContent(String.valueOf(width));
        append(size, LevelFormat.HEIGHT).setTextContent(String.valueOf(height));

        appendRules(root, level);

        org.w3c.dom.Element grid = append(root, LevelFormat.GRID);
        grid.setAttribute(LevelFormat.STATE, LevelFormat.INITIAL_STATE);
        for (int y = 0; y < height; y++) {
            org.w3c.dom.Element line = append(grid, LevelFormat.LINE);
            line.setAttribute(LevelFormat.INDEX, String.valueOf(y));
            for (int x = 0; x < width; x++) {
                org.w3c.dom.Element item = append(line, LevelFormat.ITEM);
                item.setAttribute(LevelFormat.INDEX, String.valueOf(x));
                appendSprite(item, level.get(x + Level.BORDER, y + Level.BORDER));
            }
        }
        return serialize(document);
    }

    private static void appendRules(org.w3c.dom.Element root, Level level) {
        if (level.getDiamondQuota().isEmpty() && level.getTimeLimit().isEmpty()) {
            return;
        }
        org.w3c.dom.Element rules = append(root, LevelFormat.RULES);
        level.getDiamondQuota().ifPresent(quota ->
                append(rules, LevelFormat.DIAMOND_QUOTA).setTextContent(String.valueOf(quota)));
        level.getTimeLimit().ifPresent(seconds ->
                append(rules, LevelFormat.TIME_LIMIT).setTextContent(String.valueOf(seconds)));
    }

    private static void appendSprite(org.w3c.dom.Element item, Element element) {
        org.w3c.dom.Element sprite = append(item, LevelFormat.SPRITE);
        sprite.setAttribute(LevelFormat.SPRITE_GROUP, LevelFormat.FIELD_GROUP);
        sprite.setAttribute(LevelFormat.SPRITE_NAME, element.getType().id());
        sprite.setAttribute(LevelFormat.STATE, LevelFormat.INITIAL_STATE);
        if (element.isConvertible()) {
            sprite.setAttribute(LevelFormat.CONVERTIBLE, LevelFormat.CONVERTIBLE_YES);
        }
    }

    private static org.w3c.dom.Element append(Node parent, String name) {
        Document document = parent instanceof Document d ? d : parent.getOwnerDocument();
        return (org.w3c.dom.Element) parent.appendChild(document.createElement(name));
    }

    private static byte[] serialize(Document document) throws IOException {
        DOMImplementationLS implementation;
        try {
            implementation = (DOMImplementationLS) DOMImplementationRegistry.newInstance().getDOMImplementation("LS");
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            throw new IllegalStateException("XML serializer not available", e);
        }

        ByteArrayOutputStream content = new ByteArrayOutputStream();
        LSOutput output = implementation.createLSOutput();
        output.setEncoding(StandardCharsets.UTF_8.name());
        output.setByteStream(content);
        if (!implementation.createLSSerializer().write(document, output)) {
            throw new IOException("The level could not be converted to XML");
        }
        return content.toByteArray();
    }
}
