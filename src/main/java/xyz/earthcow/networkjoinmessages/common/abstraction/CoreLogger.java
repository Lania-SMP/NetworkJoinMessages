package xyz.earthcow.networkjoinmessages.common.abstraction;

public interface CoreLogger {

    void info(String message);

    void debug(String message);

    void warn(String message);

    void severe(String message);

    void error(String message, Throwable throwable);
}
