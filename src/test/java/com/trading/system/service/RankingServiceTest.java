package com.trading.system.service;

import com.trading.system.domain.User;
import com.trading.system.repository.InMemoryUserRepository;
import com.trading.system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RankingServiceTest {
    private RankingService rankingService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        rankingService = new RankingService(userRepository);
    }

    @Test
    void shouldAssignRank1ToHighestGemCount() {
        User user1 = new User("user1", "User1");
        user1.addGems(100);
        userRepository.save(user1);

        User user2 = new User("user2", "User2");
        user2.addGems(50);
        userRepository.save(user2);

        rankingService.updateRanks();

        assertEquals(1, user1.getRank());
        assertEquals(2, user2.getRank());
    }

    @Test
    void shouldHandleTiesByAssigningSameRank() {
        User user1 = new User("user1", "User1");
        user1.addGems(100);
        userRepository.save(user1);

        User user2 = new User("user2", "User2");
        user2.addGems(100);
        userRepository.save(user2);

        User user3 = new User("user3", "User3");
        user3.addGems(50);
        userRepository.save(user3);

        rankingService.updateRanks();

        assertEquals(1, user1.getRank());
        assertEquals(1, user2.getRank()); // Same rank for tie
        assertEquals(3, user3.getRank()); // Next rank is 3 (skips 2)
    }

    @Test
    void shouldGetTopNUsers() {
        for (int i = 1; i <= 5; i++) {
            User user = new User("user" + i, "User" + i);
            user.addGems(100 - i * 10);
            userRepository.save(user);
        }

        var topUsers = rankingService.getTopUsers(3);

        assertEquals(3, topUsers.size());
        assertEquals("user1", topUsers.get(0).getUserId());
        assertEquals(90, topUsers.get(0).getGemCount());
    }

    @Test
    void shouldHandleEmptyUserList() {
        var topUsers = rankingService.getTopUsers(10);
        assertTrue(topUsers.isEmpty());
    }
}


