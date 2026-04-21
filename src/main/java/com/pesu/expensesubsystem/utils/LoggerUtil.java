package com.pesu.expensesubsystem.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    public static void logInfo(String message) {
        System.out.println("[INFO] " + LocalDateTime.now().format(FORMATTER) + " - " + message);
    }
    
    public static void logWarning(String message) {
        System.err.println("[WARN] " + LocalDateTime.now().format(FORMATTER) + " - " + message);
    }
    
    public static void logError(String message, Throwable t) {
        System.err.println("[ERROR] " + LocalDateTime.now().format(FORMATTER) + " - " + message);
        if (t != null) t.printStackTrace();
    }
    
    public static void logError(String message) {
        logError(message, null);
    }
    
    public static void logDebug(String message) {
        System.out.println("[DEBUG] " + LocalDateTime.now().format(FORMATTER) + " - " + message);
    }
}
