package com.carddraft.draftsim.auth.repository;

import com.carddraft.draftsim.auth.model.sessionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface authRepository extends JpaRepository<sessionModel, UUID> {

    Optional<sessionModel> findByToken(String token);

    List<sessionModel> findByUserId(Long userId);

    // For logout
    @Transactional
    void deleteByToken(String token);
}
