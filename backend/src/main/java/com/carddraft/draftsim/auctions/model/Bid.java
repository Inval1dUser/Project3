package com.carddraft.draftsim.auctions.model;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="bids")
@Getter
@Setter
@NoArgsConstructor

public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Multiple bids can belong to the same auction. Hibernate load auction details only when needed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="auction_id", nullable = false)
    private Auction auction;

    @Column(name="bidder_id", nullable = false)
    private UUID bidderId;

    @Column(name="bid_amount", nullable = false)
    private Integer bidAmount;

    //Hibernate does not update the original bid time
    @Column(name="bid_time", nullable = false, updatable = false)
    private Instant bidTime;

    //automatically sets the time before saving a new bid
    @PrePersist
    protected void onCreate(){
        bidTime = Instant.now();
    }

}
