package com.trading.system.service;

import com.trading.system.domain.User;
import com.trading.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

@Service
public class RankingService {
    private static final Logger log = LoggerFactory.getLogger(RankingService.class);
    
    private final UserRepository userRepository;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public RankingService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Recalculates ranks for all users based on gem count.
     * Handles ties by assigning the same rank to users with equal gem counts.
     * Efficient O(n log n) operation.
     */
    public void updateRanks() {
        lock.writeLock().lock();
        try {
            List<User> users = userRepository.findAll();
            
            // Sort by gem count descending, then by userId ascending for stable tie-breaking
            List<User> sortedUsers = users.stream()
                    .sorted(Comparator.comparing(User::getGemCount)
                            .reversed()
                            .thenComparing(User::getUserId))
                    .collect(Collectors.toList());
            
            // Assign ranks (handling ties)
            int currentRank = 1;
            int previousGems = Integer.MAX_VALUE;
            
            for (User user : sortedUsers) {
                int currentGems = user.getGemCount();
                
                // If gem count is different from previous, update rank
                if (currentGems < previousGems) {
                    currentRank = getRankForPosition(sortedUsers, currentRank, currentGems);
                }
                
                user.setRank(currentRank);
                previousGems = currentGems;
            }
            
            log.debug("Updated ranks for {} users", sortedUsers.size());
        } finally {
            lock.writeLock().unlock();
        }
    }

    private int getRankForPosition(List<User> sortedUsers, int startIndex, int gemCount) {
        // Find first user with this gem count
        for (int i = 0; i < sortedUsers.size(); i++) {
            if (sortedUsers.get(i).getGemCount() == gemCount) {
                return i + 1; // Ranks are 1-indexed
            }
        }
        return startIndex;
    }

    /**
     * Gets top N users by gem count (leaderboard).
     * Thread-safe read operation.
     */
    public List<User> getTopUsers(int topN) {
        lock.readLock().lock();
        try {
            List<User> users = userRepository.findAll();
            
            return users.stream()
                    .sorted(Comparator.comparing(User::getGemCount)
                            .reversed()
                            .thenComparing(User::getUserId))
                    .limit(Math.max(1, topN))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Gets the leaderboard with ranks already calculated.
     * Updates ranks if needed before returning results.
     */
    public List<User> getLeaderboard(int topN) {
        // Update ranks first (without holding any lock)
        updateRanks();
        
        // Then acquire read lock to get the leaderboard
        lock.readLock().lock();
        try {
            return userRepository.findAll().stream()
                    .sorted(Comparator.comparing(User::getRank)
                            .thenComparing(User::getGemCount).reversed()
                            .thenComparing(User::getUserId))
                    .limit(Math.max(1, topN))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Gets the total count of users efficiently.
     */
    public int getTotalUserCount() {
        lock.readLock().lock();
        try {
            return userRepository.findAll().size();
        } finally {
            lock.readLock().unlock();
        }
    }
}


