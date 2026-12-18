package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class AppLogger {
    public static void info(String module, String userId, String action, String targetId, String status, String message) {
        logAction(module, "INFO", userId, action, targetId, status, message, null);
    }

    public static void debug(String module, String message) {
        logAction(module, "DEBUG", null, null, null, null, message, null);
    }

    public static void warn(String module, String message) {
        logAction(module, "WARN", null, null, null, null, message, null);
    }

    public static void error(String module, String message, Throwable t) {
        logAction(module, "ERROR", null, null, null, null, message, t);
    }

    public static void fatal(String module, String message, Throwable t) {
        logAction(module, "ERROR", null, null, null, null, "[FATAL] " + message, t);
    }

    public static void logAction(String module, String level, String userId, String action, String targetId, String status, String message, Throwable t) {
        Logger logger = LoggerFactory.getLogger(module);

        MDC.put("USER_ID", userId != null && !userId.isEmpty() ? userId : "N/A");
        MDC.put("ACTION", action != null && !action.isEmpty() ? action : "N/A");
        MDC.put("TARGET_ID", targetId != null && !targetId.isEmpty() ? targetId : "N/A");
        MDC.put("STATUS", status != null && !status.isEmpty() ? status : "N/A");

        try {
            switch (level.toUpperCase()) {
                case "DEBUG":
                    if (t != null) logger.debug(message, t);
                    else logger.debug(message);
                    break;
                case "WARN":
                    if (t != null) logger.warn(message, t);
                    else logger.warn(message);
                    break;
                case "ERROR":
                    if (t != null) logger.error(message, t);
                    else logger.error(message);
                    break;
                case "INFO":
                default:
                    if (t != null) logger.info(message, t);
                    else logger.info(message);
                    break;
            }
        } finally {
            MDC.clear();
        }
    }
}
