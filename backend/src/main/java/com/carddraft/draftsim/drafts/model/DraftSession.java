package com.carddraft.draftsim.drafts.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(
        name = "DRAFT_SESSIONS"
)
public class DraftSession {
    @Id
    @GeneratedValue(
            strategy = GenerationType.UUID
    )
    private UUID id;
    private UUID userId;
    private Long setId;
    private Integer ratesVersion;
    private Long seed;
    private Instant openedAt;

    public DraftSession(UUID userId, Long setId, Integer ratesVersion, Long seed, Instant openedAt) {
        this.userId = userId;
        this.setId = setId;
        this.ratesVersion = ratesVersion;
        this.seed = seed;
        this.openedAt = openedAt;
    }
}
