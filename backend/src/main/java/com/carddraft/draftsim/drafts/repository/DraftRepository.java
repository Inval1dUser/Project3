package com.carddraft.draftsim.drafts.repository;

import com.carddraft.draftsim.drafts.model.DraftSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DraftRepository extends JpaRepository<DraftSession, UUID> { }
