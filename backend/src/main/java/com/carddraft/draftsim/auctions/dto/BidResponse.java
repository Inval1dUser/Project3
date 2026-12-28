package com.carddraft.draftsim.auctions.dto;

import java.time.Instant;

public record BidResponse(
        Long id,
        Long auctionId,
        Long bidderId,
        Integer bidAmount,
        Instant bidTime
) {
}
