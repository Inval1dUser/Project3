package com.carddraft.draftsim.auctions.dto;

import com.carddraft.draftsim.auctions.model.AuctionStatus;

import java.time.Instant;
import java.util.UUID;

public record AuctionResponse(
        Long id,
        UUID sellerId,
        UUID ownedCardId,
        Integer startingPrice,
        Integer currentBid,
        UUID highestBidderId,
        Integer buyNowPrice,
        Instant startTime,
        Instant endTime,
        AuctionStatus status
) {
}
