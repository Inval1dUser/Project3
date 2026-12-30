package com.carddraft.draftsim.auth.repository;

import com.carddraft.draftsim.users.User;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository {
    Optional<User> findByUsername(String user);

    Optional<User> findByUserId(UUID uuid);

    @Transactional
    void deleteByUserId(UUID uuid);
}
