package reviewclassifier.adapters.outbound;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import reviewclassifier.domain.ReviewLog;

public final class ReviewLogger implements ReviewLog, AutoCloseable {
    private final Logger logger = Logger.getAnonymousLogger();
    private final FileHandler handler;

    public ReviewLogger(String logPath) throws IOException {
        handler = new FileHandler(logPath, true);
        handler.setFormatter(new Formatter() {
            @Override
            public String format(LogRecord record) {
                return record.getInstant() + " " + record.getMessage()
                    + System.lineSeparator();
            }
        });
        logger.setUseParentHandlers(false);
        logger.addHandler(handler);
    }

    @Override
    public void logSentiment(String sentiment) {
        logger.info("sentiment=" + sentiment);
    }

    @Override
    public void close() {
        logger.removeHandler(handler);
        handler.close();
    }

    public void logModelUnavailable(Exception error) {
        logger.warning("model=unavailable cause=" + error.getClass().getSimpleName());
    }
}