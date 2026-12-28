package com.carddraft.draftsim.auctions.dto;

import com.carddraft.draftsim.auctions.model.AuctionStatus;

import java.time.Instant;

public record AuctionResponse(
        Long id,
        Long sellerId,
        Long ownedCardId,
        Integer startingPrice,
        Integer currentBid,
        Long highestBidderId,
        Integer buyNowPrice,
        Instant startTime,
        Instant endTime,
        AuctionStatus status
) {
}
