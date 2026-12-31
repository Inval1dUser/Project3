package com.carddraft.draftsim.mycards.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table( name = "owned_cards" )
public class OwnedCard {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "card_id", nullable = false)
    private Long cardId;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "pick_index", nullable = false)
    private Integer pickIndex;

    @Column(name = "accuired_at", nullable = false)
    private Instant accuiredAt;

    @Column(name = "sold_at")
    private Instant soldAt;
    
}
