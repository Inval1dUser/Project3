package com.carddraft.draftsim.drafts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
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
    private Long packTypeId;
    private Integer ratesVersion;
    private Long seed;
    private Instant openedAt;
}
