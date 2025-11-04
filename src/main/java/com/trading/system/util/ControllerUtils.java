package com.trading.system.util;

import com.trading.system.domain.User;
import com.trading.system.service.UserService;

public class ControllerUtils {
    
    public static User validateUserExists(UserService userService, String userId) {
        return userService.getUser(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }
    
    private ControllerUtils() {
        // Utility class - prevent instantiation
    }
}

