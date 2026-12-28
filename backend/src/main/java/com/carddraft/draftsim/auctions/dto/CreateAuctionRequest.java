package com.carddraft.draftsim.auctions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAuctionRequest (

    @NotNull(message="Card Id is required")
    @Positive(message="Card Id must be positive")
    Long ownedCardId,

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
