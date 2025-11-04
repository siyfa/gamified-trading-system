package com.trading.system.service;

import com.trading.system.domain.User;
import com.trading.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    private final UserRepository userRepository;
    private final RankingService rankingService;

    public UserService(UserRepository userRepository, RankingService rankingService) {
        this.userRepository = userRepository;
        this.rankingService = rankingService;
    }

    public User createUser(String username) {
        // Check if username already exists (case-insensitive)
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        
        // Generate unique userId (UUID collision is extremely rare, but I handle it)
        String userId;
        int attempts = 0;
        do {
            userId = UUID.randomUUID().toString();
            attempts++;
            if (attempts > 10) {
                throw new IllegalStateException("Failed to generate unique user ID after multiple attempts");
            }
        } while (userRepository.existsById(userId));
        
        User user = new User(userId, username);
        userRepository.save(user);
        rankingService.updateRanks();
        
        log.info("Created user: {} ({})", userId, username);
        return user;
    }

    public Optional<User> getUser(String userId) {
        return userRepository.findById(userId);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(String userId) {
        // Check if user exists before deleting
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        
        userRepository.deleteById(userId);
        rankingService.updateRanks();
        log.info("Deleted user: {}", userId);
    }
}


