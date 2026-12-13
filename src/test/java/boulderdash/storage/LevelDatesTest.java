package boulderdash.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelDatesTest {

    @Test
    void parsesIsoInstant() {
        assertEquals(Optional.of(Instant.parse("2024-03-01T12:00:00Z")),
                LevelDates.parse("2024-03-01T12:00:00Z"));
    }

    @Test
    void parsesLegacyFormatAsUtc() {
        assertEquals(Optional.of(Instant.parse("2019-01-02T03:04:05Z")),
                LevelDates.parse("2019-01-02/03:04:05"));
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertEquals(Optional.of(Instant.parse("2024-03-01T12:00:00Z")),
                LevelDates.parse("\n   2024-03-01T12:00:00Z  \n"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "0000-00-00/00:00:00",   // old placeholder
            "2023-02-30/00:00:00",   // no such day, would be rolled over by a lenient parser
            "2023-13-01T00:00:00Z",  // no such month
            "yesterday"
    })
    void missingOrInvalidDatesAreUnknown(String value) {
        assertTrue(LevelDates.parse(value).isEmpty());
    }

    @Test
    void formatsAsIsoUtcWithSecondPrecision() {
        assertEquals("2024-03-01T12:00:00Z",
                LevelDates.format(Instant.parse("2024-03-01T12:00:00.987654Z")));
    }

    @Test
    void formatThenParseRoundTrips() {
        Instant instant = Instant.parse("2025-06-15T08:30:00Z");

        assertEquals(Optional.of(instant), LevelDates.parse(LevelDates.format(instant)));
    }
}
