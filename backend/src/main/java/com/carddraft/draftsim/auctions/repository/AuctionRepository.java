package com.carddraft.draftsim.auctions.repository;

import com.carddraft.draftsim.auctions.model.Auction;
import com.carddraft.draftsim.auctions.model.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findByStatus(AuctionStatus status);

    List<Auction> findBySellerId(UUID sellerId);

    //find auctions that have reached their closing time
    List<Auction>  findByStatusAndEndTimeLessThanEqual(AuctionStatus status, Instant endTime);

    boolean existsByOwnedCardIdAndStatus(UUID ownedCardId, AuctionStatus status);

    //active auctions that have not expired
    List<Auction> findByStatusAndEndTimeAfter(AuctionStatus status, Instant currentTime);
}
