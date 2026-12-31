package com.carddraft.draftsim.mycards.dto;

import java.time.Instant;
import java.util.UUID;

public record MyCardResponse(
    UUID ownerId,
    Long cardId,
    String name,
    String imageUrl,
    String rarity,
    String cardType,
    Integer sellValue,
    Instant acquiredAt,
    UUID ownedCardId
) {}
