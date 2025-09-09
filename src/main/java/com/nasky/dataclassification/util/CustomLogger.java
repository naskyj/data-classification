package com.nasky.dataclassification.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomLogger {

    private Logger logger;

    public CustomLogger(Class<?> clazz) {

        this.logger = LoggerFactory.getLogger(clazz);
    }

    public void logInfo(String message) {
        logger.info(message);
    }

    public void logError(String message) {
        logger.error(message);
    }

    public void logSevere(String message) {
        logger.error("SEVERE: " + message);
    }

    public void logCustomLevel(String level, String message) {
        logger.info(level + ": " + message);
    }

    public void logIf(boolean condition, String message) {
        if (condition) {
            logger.info(message);
        }
    }
}

