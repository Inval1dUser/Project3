package com.carddraft.draftsim.auctions.dto;

import java.time.Instant;
import java.util.UUID;

public record BidResponse(
        Long id,
        Long auctionId,
        UUID bidderId,
        Integer bidAmount,
        Instant bidTime
) {
}
