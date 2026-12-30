package com.carddraft.draftsim.auth.repository;

import com.carddraft.draftsim.auth.model.SessionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthRepository extends JpaRepository<SessionModel, UUID> {

    Optional<SessionModel> findByToken(String token);

    List<SessionModel> findByUserId(Long userId);

    // For logout
    @Transactional
    void deleteByToken(String token);
}
