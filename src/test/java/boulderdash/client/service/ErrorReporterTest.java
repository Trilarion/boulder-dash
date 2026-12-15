package boulderdash.client.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks what is logged. Dialogs stay disabled, as they need a running JavaFX application.
 */
class ErrorReporterTest {

    private final Logger logger = Logger.getLogger(ErrorReporter.class.getName());
    private final List<LogRecord> logged = new CopyOnWriteArrayList<>();
    private final Handler recorder = new Handler() {
        @Override
        public void publish(LogRecord entry) {
            logged.add(entry);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };
    private final Thread.UncaughtExceptionHandler previousHandler = Thread.getDefaultUncaughtExceptionHandler();

    @BeforeEach
    void recordLog() {
        logger.setUseParentHandlers(false);
        logger.addHandler(recorder);
    }

    @AfterEach
    void restore() {
        logger.removeHandler(recorder);
        logger.setUseParentHandlers(true);
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
    }

    private void assertLogged(String message, Throwable error) {
        assertEquals(1, logged.size());
        assertEquals(Level.SEVERE, logged.getFirst().getLevel());
        assertEquals(message, logged.getFirst().getMessage());
        assertSame(error, logged.getFirst().getThrown());
    }

    @Test
    void errorsOfTheDialogServiceAreLogged() {
        Exception error = new Exception("cause");

        new FxDialogService().showError("Something failed", error);

        assertLogged("Something failed", error);
    }

    @Test
    void exceptionsThatNoOneCatchesAreLogged() throws Exception {
        RuntimeException error = new RuntimeException("not caught");
        ErrorReporter.install();

        Thread thread = new Thread(() -> {
            throw error;
        });
        thread.start();
        thread.join();

        assertLogged("Unexpected error", error);
    }
}
