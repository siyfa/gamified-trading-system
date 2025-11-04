package com.trading.system.service;

import com.trading.system.domain.User;
import com.trading.system.repository.InMemoryUserRepository;
import com.trading.system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private UserService userService;
    private UserRepository userRepository;
    private RankingService rankingService;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        rankingService = new RankingService(userRepository);
        userService = new UserService(userRepository, rankingService);
    }

    @Test
    void shouldCreateUserWithUniqueId() {
        User user = userService.createUser("testuser");

        assertNotNull(user);
        assertNotNull(user.getUserId());
        assertEquals("testuser", user.getUsername());
        assertEquals(0, user.getGemCount());
        assertTrue(userRepository.existsById(user.getUserId()));
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        userService.createUser("testuser");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("testuser");
        });
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExistsCaseInsensitive() {
        userService.createUser("testuser");

        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("TESTUSER");
        });
    }

    @Test
    void shouldGetUserById() {
        User created = userService.createUser("testuser");

        var user = userService.getUser(created.getUserId());

        assertTrue(user.isPresent());
        assertEquals("testuser", user.get().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        var user = userService.getUser("non-existent");

        assertTrue(user.isEmpty());
    }

    @Test
    void shouldGetAllUsers() {
        userService.createUser("user1");
        userService.createUser("user2");
        userService.createUser("user3");

        var users = userService.getAllUsers();

        assertEquals(3, users.size());
    }

    @Test
    void shouldDeleteUser() {
        User user = userService.createUser("testuser");
        String userId = user.getUserId();

        userService.deleteUser(userId);

        assertFalse(userRepository.existsById(userId));
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        assertThrows(IllegalArgumentException.class, () -> {
            userService.deleteUser("non-existent");
        });
    }

    @Test
    void shouldUpdateRanksAfterUserCreation() {
        userService.createUser("user1");
        userService.createUser("user2");

        var user1 = userRepository.findByUsername("user1");
        var user2 = userRepository.findByUsername("user2");

        assertTrue(user1.isPresent());
        assertTrue(user2.isPresent());
        // Both should have rank 1 initially (tied at 0 gems)
        assertEquals(1, user1.get().getRank());
        assertEquals(1, user2.get().getRank());
    }
}

