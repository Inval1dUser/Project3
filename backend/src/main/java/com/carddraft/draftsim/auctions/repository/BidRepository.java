package com.carddraft.draftsim.auctions.repository;

import com.carddraft.draftsim.auctions.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BidRepository extends JpaRepository<Bid, Long> {

    //auction's bidding history
    List<Bid> findByAuctionIdOrderByBidTimeDesc(Long auctionId);

    //find highest bid for an auction
    Optional<Bid> findTopByAuctionOrderByBidAmountDesc(Long auctionId);

    //all bids placed by a specific user
    List<Bid> findByBidderIdOrderByBidTimeDesc(UUID bidderId);

    //total no of bids on an auction
    Long countByAuctionId(Long auctionId);
}
