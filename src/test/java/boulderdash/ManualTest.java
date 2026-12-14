package boulderdash;

import boulderdash.client.service.HelpPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the built user manual in the resources, see docs/manual/build.py.
 */
class ManualTest {

    private static final Path MANUAL = Path.of("src", "main", "resources", "manual");
    private static final Pattern HTML_LINK = Pattern.compile("(?:href|src)=\"([^\"]+)\"");
    private static final Pattern CSS_LINK = Pattern.compile("url\\(\"?([^)\"]+)\"?\\)");

    @ParameterizedTest
    @EnumSource
    void pageExists(HelpPage page) {
        assertNotNull(ManualTest.class.getResource(page.path()));
    }

    @Test
    void linksAndPicturesExist() throws IOException {
        List<String> broken = new ArrayList<>();
        int checked = 0;
        for (Path file : filesOfTheManual()) {
            Pattern pattern = file.toString().endsWith(".html") ? HTML_LINK
                    : file.endsWith("custom.css") ? CSS_LINK : null;
            if (pattern == null) {
                continue;
            }
            Matcher matcher = pattern.matcher(Files.readString(file));
            while (matcher.find()) {
                checked++;
                if (!exists(file, matcher.group(1))) {
                    broken.add(file.getFileName() + " links " + matcher.group(1));
                }
            }
        }
        assertEquals(List.of(), broken);
        assertTrue(checked > 0);
    }

    @Test
    void containsNoScripts() throws IOException {
        for (Path file : filesOfTheManual()) {
            assertFalse(file.toString().endsWith(".js"), file.toString());
            if (file.toString().endsWith(".html")) {
                assertFalse(Files.readString(file).contains("<script"), file.toString());
            }
        }
    }

    private static List<Path> filesOfTheManual() throws IOException {
        try (Stream<Path> files = Files.walk(MANUAL)) {
            return files.filter(Files::isRegularFile).toList();
        }
    }

    /** Whether the target of a link is a file of the manual, and contains the anchor if there is one. */
    private static boolean exists(Path file, String link) throws IOException {
        String[] parts = link.split("#", 2);
        // also refuses a suffix like ?v=1, as it is not found in a jar
        if (parts[0].contains("?") || parts[0].contains(":")) {
            return false;
        }
        Path target = parts[0].isEmpty() ? file : file.resolveSibling(parts[0]);
        return Files.isRegularFile(target)
                && (parts.length == 1 || Files.readString(target).contains("id=\"" + parts[1] + "\""));
    }
}
