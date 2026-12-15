package boulderdash.client.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SoundTest {

    @ParameterizedTest
    @EnumSource
    void audioFileExists(Sound sound) {
        assertNotNull(SoundTest.class.getResource("/audio/sounds/" + sound.fileName() + ".mp3"));
    }
}
