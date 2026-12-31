package com.carddraft.draftsim.mycards.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.carddraft.draftsim.mycards.entity.OwnedCard;

public interface OwnedCardRepository extends JpaRepository<OwnedCard, UUID> {

    interface OwnedCardRow {
        UUID getOwnedCardId();
        UUID getOwnerId();
        Long getCardId();
        String getName();
        String getImageUrl();
        String getRarity();
        String getCardType();
        Integer getSellValue();
        Instant getAcquiredAt();
    }

    @Query(value = """
            SELECT o.id AS "ownedCardId", o.user_id AS "ownerId", o.card_id AS "cardId",
                   c.name AS "name", c.image_url AS "imageUrl", c.rarity AS "rarity",
                   c.card_type AS "cardType", c.sell_value AS "sellValue", o.acquired_at AS "acquiredAt"
            FROM owned_cards o
            JOIN users u ON u.id = o.user_id
            JOIN cards c ON c.id = o.card_id
            WHERE u.username = :username AND o.sold_at IS NULL
            ORDER BY o.acquired_at DESC
            """, nativeQuery = true)
    List<OwnedCardRow> getMyCardsByUsername(@Param("username") String username);
}
