package xyz.earthcow.networkjoinmessages.velocity.abstraction;

import org.slf4j.Logger;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreLogger;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;

public class VelocityLogger implements CoreLogger {

    private final Logger velocityLogger;

    public VelocityLogger(Logger velocityLogger) {
        this.velocityLogger = velocityLogger;
    }

    @Override
    public void info(String message) {
        velocityLogger.info(message);
    }

    @Override
    public void debug(String message) {
        if (ConfigManager.isDebugEnabled()) {
            velocityLogger.debug(message);
        }
    }

    @Override
    public void warn(String message) {
        velocityLogger.warn(message);
    }

    @Override
    public void severe(String message) {
        velocityLogger.error(message);
    }

    @Override
    public void error(String message, Throwable throwable) {
        velocityLogger.error(message, throwable);
    }
}
