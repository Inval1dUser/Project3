package com.carddraft.draftsim.auctions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BidRequest(

        @NotNull(message="Bid amount is required")
        @Positive(message="Bid amount must be positive")
        Integer bidAmount
) {
}
