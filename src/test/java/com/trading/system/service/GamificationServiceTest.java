package com.trading.system.service;

import com.trading.system.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GamificationServiceTest {
    private GamificationService gamificationService;
    private User user;

    @BeforeEach
    void setUp() {
        gamificationService = new GamificationService();
        user = new User("user1", "TestUser");
    }

    @Test
    void shouldAwardOneGemPerTrade() {
        int initialGems = user.getGemCount();
        gamificationService.awardGemsForTrade(user);
        
        assertEquals(initialGems + 1, user.getGemCount());
        assertEquals(1, user.getTotalTrades());
    }

    @Test
    void shouldAwardBonusGemsAt5Trades() {
        // Simulate 4 trades
        for (int i = 0; i < 4; i++) {
            gamificationService.awardGemsForTrade(user);
        }
        int gemsAt4 = user.getGemCount();
        
        // 5th trade should trigger milestone bonus
        gamificationService.awardGemsForTrade(user);
        
        assertEquals(gemsAt4 + 1 + 5, user.getGemCount()); // 1 gem + 5 bonus
        assertEquals(5, user.getTotalTrades());
    }

    @Test
    void shouldAwardBonusGemsAt10Trades() {
        // Simulate 9 trades
        for (int i = 0; i < 9; i++) {
            gamificationService.awardGemsForTrade(user);
        }
        int gemsAt9 = user.getGemCount();
        
        // 10th trade should trigger milestone bonus
        gamificationService.awardGemsForTrade(user);
        
        assertEquals(gemsAt9 + 1 + 10, user.getGemCount()); // 1 gem + 10 bonus
        assertEquals(10, user.getTotalTrades());
    }

    @Test
    void shouldAwardStreakBonusAt3ConsecutiveTrades() {
        gamificationService.awardGemsForTrade(user);
        gamificationService.awardGemsForTrade(user);
        int gemsAt2 = user.getGemCount();
        
        // 3rd consecutive trade should trigger streak bonus
        gamificationService.awardGemsForTrade(user);
        
        assertEquals(gemsAt2 + 1 + 3, user.getGemCount()); // 1 gem + 3 streak bonus
        assertEquals(3, user.getConsecutiveTrades());
    }

    @Test
    void shouldResetStreak() {
        user.incrementConsecutiveTrades();
        user.incrementConsecutiveTrades();
        
        gamificationService.resetStreak(user);
        
        assertEquals(0, user.getConsecutiveTrades());
    }
}


