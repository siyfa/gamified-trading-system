package com.trading.system.service;

import com.trading.system.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class GamificationService {
    private static final Logger log = LoggerFactory.getLogger(GamificationService.class);
    
    private static final int GEMS_PER_TRADE = 1;
    private static final int MILESTONE_5_TRADES = 5;
    private static final int MILESTONE_10_TRADES = 10;
    private static final int BONUS_5_TRADES = 5;
    private static final int BONUS_10_TRADES = 10;
    private static final int STREAK_THRESHOLD = 3;
    private static final int STREAK_BONUS = 3;

    public void awardGemsForTrade(User user) {
        // Award 1 gem per trade
        int gemsBefore = user.getGemCount();
        user.addGems(GEMS_PER_TRADE);
        user.incrementTotalTrades();
        
        log.debug("Awarded {} gem(s) for trade to user {} (total trades: {})", 
                  GEMS_PER_TRADE, user.getUserId(), user.getTotalTrades());
        
        // Check milestones
        checkMilestones(user, gemsBefore);
        
        // Check trading streak
        checkTradingStreak(user);
    }

    private void checkMilestones(User user, int gemsBefore) {
        int totalTrades = user.getTotalTrades();
        int gemsAwarded = 0;
        
        if (totalTrades == MILESTONE_5_TRADES) {
            user.addGems(BONUS_5_TRADES);
            gemsAwarded += BONUS_5_TRADES;
            log.info("Milestone reached! User {} completed {} trades, awarded {} bonus gems", 
                     user.getUserId(), MILESTONE_5_TRADES, BONUS_5_TRADES);
        } else if (totalTrades == MILESTONE_10_TRADES) {
            user.addGems(BONUS_10_TRADES);
            gemsAwarded += BONUS_10_TRADES;
            log.info("Milestone reached! User {} completed {} trades, awarded {} bonus gems", 
                     user.getUserId(), MILESTONE_10_TRADES, BONUS_10_TRADES);
        }
        
        // Could extend for more milestones (20, 50, 100, etc.)
        if (gemsAwarded > 0) {
            log.debug("Total gems after milestone bonus: {} (was: {})", 
                     user.getGemCount(), gemsBefore);
        }
    }

    private void checkTradingStreak(User user) {
        user.incrementConsecutiveTrades();
        int consecutiveTrades = user.getConsecutiveTrades();
        
        if (consecutiveTrades % STREAK_THRESHOLD == 0) {
            int gemsBefore = user.getGemCount();
            user.addGems(STREAK_BONUS);
            log.info("Trading streak! User {} completed {} consecutive trades, awarded {} bonus gems", 
                     user.getUserId(), consecutiveTrades, STREAK_BONUS);
            log.debug("Total gems after streak bonus: {} (was: {})", 
                     user.getGemCount(), gemsBefore);
        }
    }

    public void resetStreak(User user) {
        if (user.getConsecutiveTrades() > 0) {
            log.debug("Resetting trading streak for user {}", user.getUserId());
            user.resetConsecutiveTrades();
        }
    }
}


