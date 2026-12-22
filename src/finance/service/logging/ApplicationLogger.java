package finance.service.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Shared application logger that writes finance events to a local log file.
 */
public final class ApplicationLogger {
    private static final Logger LOGGER = Logger.getLogger("finance");
    private static final Path LOG_FILE = Path.of(
            System.getProperty("user.home"),
            ".personal-finance-manager",
            "finance.log"
    );

    static {
        configureLogger();
    }

    private ApplicationLogger() {
    }

    /**
     * Returns the shared application logger.
     */
    public static Logger getLogger() {
        return LOGGER;
    }

    private static void configureLogger() {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.INFO);
        try {
            LOGGER.addHandler(createFileHandler(LOG_FILE));
        } catch (IOException exception) {
            LOGGER.log(Level.SEVERE, "Could not start file logging", exception);
        }
    }

    private static FileHandler createFileHandler(final Path logFile) throws IOException {
        Files.createDirectories(logFile.getParent());
        FileHandler fileHandler = new FileHandler(logFile.toString(), true);
        fileHandler.setFormatter(new SimpleFormatter());
        return fileHandler;
    }
}
