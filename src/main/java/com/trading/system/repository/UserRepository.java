package com.trading.system.repository;

import com.trading.system.domain.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String userId);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findAll();
    boolean existsById(String userId);
    void deleteById(String userId);
}


