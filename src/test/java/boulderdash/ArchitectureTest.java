package boulderdash;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
 * Checks which packages a package uses, see the architecture in docs/design/overview.md.
 */
class ArchitectureTest {

    private static final Path SOURCES = Path.of("src", "main", "java", "boulderdash");
    // also finds names that are used without an import
    private static final Pattern USED = Pattern.compile("\\b(?:boulderdash|javafx)\\.[a-z]+(?:\\.[a-z]+)*(?:\\.[A-Z]\\w*)?");

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "model            | ",
            "storage          | boulderdash.model",
            "client/service   | boulderdash.model boulderdash.storage javafx",
            "client/viewmodel | boulderdash.model boulderdash.storage boulderdash.client.service javafx.beans javafx.collections",
            "client/view      | boulderdash.model boulderdash.client.viewmodel boulderdash.client.service.GameTimer javafx",
    })
    void packageUsesOnlyWhatItMay(String directory, String allowedNames) throws IOException {
        List<String> allowed = new ArrayList<>(allowedNames == null ? List.of() : List.of(allowedNames.split(" ")));
        allowed.add("boulderdash." + directory.replace('/', '.'));

        List<String> violations = new ArrayList<>();
        List<Path> files;
        try (Stream<Path> found = Files.walk(SOURCES.resolve(directory))) {
            files = found.filter(file -> file.toString().endsWith(".java")).toList();
        }
        assertFalse(files.isEmpty());
        for (Path file : files) {
            // system properties and paths in strings are not packages
            Matcher matcher = USED.matcher(Files.readString(file).replaceAll("\"[^\"\n]*\"", ""));
            while (matcher.find()) {
                String used = matcher.group();
                if (allowed.stream().noneMatch(name -> used.equals(name) || used.startsWith(name + "."))) {
                    violations.add(file.getFileName() + " uses " + used);
                }
            }
        }
        assertEquals(List.of(), violations);
    }
}
