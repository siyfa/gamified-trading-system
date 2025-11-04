package com.trading.system.util;

public class ValidationConstants {
    public static final String UUID_PATTERN = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    public static final String UUID_MESSAGE = "Must be a valid UUID";
    
    private ValidationConstants() {
        // Utility class - prevent instantiation
    }
}

