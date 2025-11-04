package com.trading.system.controller;

import com.trading.system.dto.LeaderboardResponse;
import com.trading.system.dto.UserResponse;
import com.trading.system.service.RankingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {
    private final RankingService rankingService;

    public LeaderboardController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping
    public ResponseEntity<LeaderboardResponse> getLeaderboard(
            @RequestParam(defaultValue = "10") int top) {
        List<com.trading.system.domain.User> topUsers = rankingService.getLeaderboard(top);
        List<UserResponse> userResponses = topUsers.stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
        
        // Get total user count efficiently
        int totalUsers = rankingService.getTotalUserCount();
        
        return ResponseEntity.ok(new LeaderboardResponse(
            userResponses,
            totalUsers
        ));
    }
}


