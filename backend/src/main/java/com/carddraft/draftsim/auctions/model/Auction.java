package com.carddraft.draftsim.auctions.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table (name = "auctions")
@Getter
@Setter
@NoArgsConstructor
public class Auction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="seller_id", nullable = false)
    private UUID sellerId;

    @Column(name="owned_car_id", nullable = false)
    private UUID ownedCardId;

    @Column(name="starting_price", nullable = false)
    private Integer startingPrice;

    @Column(name="current_bid")
    private Integer currentBid;

    @Column(name="highest_biddder_id")
    private UUID highestBidderId;

    @Column(name="buy_now_price")
    private Integer buyNowPrice;

    @Column(name="start_time", nullable = false)
    private Instant startTime;

    @Column(name="end_time", nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuctionStatus status = AuctionStatus.ACTIVE;

    //prevents two users from overwriting each other's bids at the same time
    @Version
    private Long version;

}