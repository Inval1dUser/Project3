package com.carddraft.draftsim.auctions.service;

import com.carddraft.draftsim.auctions.dto.AuctionResponse;
import com.carddraft.draftsim.auctions.dto.BidRequest;
import com.carddraft.draftsim.auctions.dto.BidResponse;
import com.carddraft.draftsim.auctions.dto.CreateAuctionRequest;
import com.carddraft.draftsim.auctions.exception.AuctionClosedException;
import com.carddraft.draftsim.auctions.exception.AuctionNotFoundException;
import com.carddraft.draftsim.auctions.exception.InvalidAuctionException;
import com.carddraft.draftsim.auctions.exception.InvalidBidException;
import com.carddraft.draftsim.auctions.model.Auction;
import com.carddraft.draftsim.auctions.model.AuctionStatus;
import com.carddraft.draftsim.auctions.model.Bid;
import com.carddraft.draftsim.auctions.repository.AuctionRepository;
import com.carddraft.draftsim.auctions.repository.BidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;

    //converts an auction entity into an auction response DTO
    private AuctionResponse mapToAuctionResponse(Auction auction){
        return new AuctionResponse(
                                    auction.getId(),
                                    auction.getSellerId(),
                                    auction.getOwnedCardId(),
                                    auction.getStartingPrice(),
                                    auction.getCurrentBid(),
                                    auction.getHighestBidderId(),
                                    auction.getBuyNowPrice(),
                                    auction.getStartTime(),
                                    auction.getEndTime(),
                                    auction.getStatus()
        );
    }
    //converts a bid entity into a bid response DTO
    private BidResponse mapToBidResponse(Bid bid){
        return new BidResponse(
                bid.getId(),
                bid.getAuction().getId(),
                bid.getBidderId(),
                bid.getBidAmount(),
                bid.getBidTime()
        );
    }
    //Retrieves all active auctions that have not been expired
    @Transactional(readOnly = true)
    public List<AuctionResponse> getActiveAuctions(){
        return auctionRepository.findByStatusAndEndTimeAfter(AuctionStatus.ACTIVE, Instant.now()).stream().map(this::mapToAuctionResponse).toList();
    }
    @Transactional(readOnly = true)
    public AuctionResponse getAuctionById(Long auctionId){
        Auction auction = auctionRepository.findById(auctionId).orElseThrow(() -> new AuctionNotFoundException(auctionId));
        return mapToAuctionResponse(auction);
    }
    @Transactional(readOnly = true)
    public List<BidResponse> getBidHistory(Long auctionId){
        if(!auctionRepository.existsById(auctionId)){
            throw new AuctionNotFoundException(auctionId);
        }
        return bidRepository.findByAuctionIdOrderByBidTimeDesc(auctionId).stream().map(this::mapToBidResponse).toList();
    }
    @Transactional
    public AuctionResponse createAuction(UUID sellerId, CreateAuctionRequest request){
        if(request.buyNowPrice() != null && request.buyNowPrice() <= request.startingPrice()){
            throw new InvalidAuctionException("Buy now price must be greater than the starting price.");
        }
        if(auctionRepository.existsByOwnedCardIdAndStatus(request.ownedCardId(), AuctionStatus.ACTIVE)){
        throw new InvalidAuctionException("This card is already listed to auction.");
        }

        //Let's set the auction start time
        Instant startTime = Instant.now();

        Auction auction = new Auction();

        //Let's set auction details
        auction.setSellerId(sellerId);
        auction.setOwnedCardId(request.ownedCardId());
        auction.setStartingPrice(request.startingPrice());
        auction.setBuyNowPrice(request.buyNowPrice());
        auction.setStartTime(startTime);
        auction.setEndTime(startTime.plus(request.durationHours(), ChronoUnit.HOURS));
        auction.setStatus(AuctionStatus.ACTIVE);

        //save auction to database
        Auction savedAuction = auctionRepository.save(auction);

        //Let's return the saved auction as a DTO
        return mapToAuctionResponse(savedAuction);
    }

    //Implement --- place bid on an active auction

    @Transactional
    public BidResponse placeBid(Long auctionId, UUID bidderId, BidRequest request){

        // find auction
        Auction auction = auctionRepository.findById(auctionId).orElseThrow(() -> new AuctionNotFoundException(auctionId));

        //check if auction is still active
        if(auction.getStatus() != AuctionStatus.ACTIVE || !auction.getEndTime().isAfter(Instant.now())){
            throw new AuctionClosedException(auctionId);
        }
        //prevent sellers from bidding their own cards
        if (auction.getSellerId().equals(bidderId)) {
            throw new InvalidBidException("You cannot bid on your own auction.");
        }

        Integer bidAmount = request.bidAmount();

        if(bidAmount < auction.getStartingPrice()){
            throw new InvalidBidException("Bid must be at least the starting price.");
        }

        if(auction.getCurrentBid() != null && bidAmount <= auction.getCurrentBid()){
            throw new InvalidBidException("Bid must be higher than the current bid.");
        }

        Bid bid = new Bid();

        bid.setAuction(auction);
        bid.setBidderId(bidderId);
        bid.setBidAmount(bidAmount);

        //update the highest bid and bidder
        auction.setCurrentBid(bidAmount);
        auction.setHighestBidderId(bidderId);

        //save the updated auction and bidding history

        auctionRepository.save(auction);
        Bid savedBid = bidRepository.save(bid);

        return mapToBidResponse(savedBid);

    }

    @Transactional
    public AuctionResponse buyNow(Long auctionId, UUID buyerId){

        Auction auction = auctionRepository.findById(auctionId).orElseThrow(() -> new AuctionNotFoundException(auctionId));

        if(auction.getStatus() != AuctionStatus.ACTIVE || !auction.getEndTime().isAfter(Instant.now())){
            throw new AuctionClosedException(auctionId);

        }

        if(auction.getBuyNowPrice() == null){
            throw new InvalidAuctionException("Buy now is not available for this auction.");
        }
        if(auction.getSellerId().equals(buyerId)){
            throw new InvalidAuctionException("You cannot buy your own card.");
        }

        //Once bidding starts, then buy now feature becomes disabled
        if(auction.getCurrentBid() != null){
            throw new InvalidAuctionException("Buy now is closed because bidding has already started.");
        }

        processBuyNowPurchase(auction, buyerId);

        auction.setStatus(AuctionStatus.SOLD);

        Auction savedAuction = auctionRepository.save(auction);
        return mapToAuctionResponse(savedAuction);

    }
    private void processBuyNowPurchase(Auction auction, UUID buyerId){
        throw new UnsupportedOperationException("Payment and ownership integration is pending.");
    }

    @Transactional
    public void closeAuction(Long auctionId){
        Auction auction = auctionRepository.findById(auctionId).orElseThrow(() -> new AuctionNotFoundException(auctionId));

        //Skip auctions that are already closed
        if(auction.getStatus() != AuctionStatus.ACTIVE){
            return;
        }
        //skip auctions that have not expired yet
        if(auction.getEndTime().isAfter(Instant.now())){
            return;
        }
        if(auction.getHighestBidderId() != null){

            processWinningBid(auction);
            auction.setStatus(AuctionStatus.SOLD);
        } else {
            releaseUnsoldCard(auction);
            auction.setStatus(AuctionStatus.EXPIRED);
        }
        auctionRepository.save(auction);
    }
    private void processWinningBid(Auction auction){
        throw new UnsupportedOperationException("Winning bid settlement integration is pending.");
    }
    private void releaseUnsoldCard(Auction auction){
        throw new UnsupportedOperationException("Card reservation integration is pending.");
    }

}
