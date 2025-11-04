package com.trading.system.controller;

import com.trading.system.domain.User;
import com.trading.system.dto.ApiResponse;
import com.trading.system.dto.CreateUserRequest;
import com.trading.system.dto.UserResponse;
import com.trading.system.service.UserService;
import com.trading.system.util.ControllerUtils;
import com.trading.system.util.ValidationConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        var user = userService.createUser(request.username());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        User user = ControllerUtils.validateUserExists(userService, userId);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteUser(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        userService.deleteUser(userId);
        Map<String, String> message = Map.of("message", "User deleted successfully");
        return ResponseEntity.ok(ApiResponse.success(message));
    }
}


