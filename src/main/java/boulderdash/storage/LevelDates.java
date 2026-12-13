package boulderdash.storage;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

/**
 * Reads and writes the created/modified timestamps stored in level files.
 * <p>
 * Dates are written as ISO-8601 UTC instants (e.g. {@code 2026-12-01T10:15:30Z}).
 * The legacy {@code yyyy-MM-dd/HH:mm:ss} (UTC) format is still accepted when reading.
 * Missing, empty or invalid values (such as the old {@code 0000-00-00/00:00:00} placeholder)
 * mean "unknown".
 */
final class LevelDates {
    /**
     * Value of the 'format' attribute of the date element written by this version.
     */
    static final String FORMAT_NAME = "iso-8601";

    private static final System.Logger LOGGER = System.getLogger(LevelDates.class.getName());
    private static final String LEGACY_PLACEHOLDER = "0000-00-00/00:00:00";

    private static final DateTimeFormatter LEGACY_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd/HH:mm:ss", Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT)
            .withZone(ZoneOffset.UTC);

    private LevelDates() {
    }

    /**
     * Parses a level date.
     *
     * @param value Text of the date element, may be null or empty
     * @return The instant, or empty if the value is missing or not a valid date
     */
    static @NotNull Optional<Instant> parse(@Nullable String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String text = value.strip();

        try {
            return Optional.of(Instant.parse(text));
        } catch (DateTimeParseException ignored) {
            // not ISO-8601, try the legacy format
        }

        try {
            return Optional.of(LEGACY_FORMATTER.parse(text, Instant::from));
        } catch (DateTimeParseException e) {
            if (!LEGACY_PLACEHOLDER.equals(text)) {
                LOGGER.log(System.Logger.Level.WARNING, "Ignoring invalid level date > " + text);
            }
            return Optional.empty();
        }
    }

    /**
     * Formats a level date as ISO-8601 UTC with second precision.
     *
     * @param instant Instant to format
     * @return Formatted date
     */
    static @NotNull String format(@NotNull Instant instant) {
        return DateTimeFormatter.ISO_INSTANT.format(instant.truncatedTo(ChronoUnit.SECONDS));
    }
}
