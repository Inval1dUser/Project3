package com.carddraft.draftsim.auctions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record CreateAuctionRequest (

    @NotNull(message="Card Id is required")
    UUID ownedCardId,

    @NotNull(message="Starting price is required")
    @Positive(message="Starting price must be positive")
    Integer startingPrice,

    @Positive(message="Buy now price must be positive")
    Integer buyNowPrice,

    @NotNull(message="Auction duration is required")
    @Positive(message="Duration must be positive")
    Integer durationHours
){

}
