package com.trading.system.dto;

import java.util.List;

public record LeaderboardResponse(
    List<UserResponse> topUsers,
    int totalUsers
) {}


