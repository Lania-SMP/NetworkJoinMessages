package xyz.earthcow.networkjoinmessages.bungee.abstraction;

import io.netty.handler.logging.LogLevel;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreLogger;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;

import java.util.logging.Level;
import java.util.logging.Logger;

public class BungeeLogger implements CoreLogger {

    private final Logger bungeeLogger;

    public BungeeLogger(Logger bungeeLogger) {
        this.bungeeLogger = bungeeLogger;
    }

    @Override
    public void info(String message) {
        bungeeLogger.info(message);
    }

    @Override
    public void debug(String message) {
        if (ConfigManager.isDebugEnabled()) {
            bungeeLogger.fine("[DEBUG] " + message);
        }
    }

    @Override
    public void warn(String message) {
        bungeeLogger.warning(message);
    }

    @Override
    public void severe(String message) {
        bungeeLogger.severe(message);
    }

    @Override
    public void error(String message, Throwable throwable) {
        severe(message + " " +  throwable.getMessage());
    }
}
