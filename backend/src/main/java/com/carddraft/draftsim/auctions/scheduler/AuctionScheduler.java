package com.carddraft.draftsim.auctions.scheduler;

import com.carddraft.draftsim.auctions.model.Auction;
import com.carddraft.draftsim.auctions.model.AuctionStatus;
import com.carddraft.draftsim.auctions.repository.AuctionRepository;
import com.carddraft.draftsim.auctions.service.AuctionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name="auctions.scheduler.enabled", havingValue = "true")
public class AuctionScheduler {

    private final AuctionRepository auctionRepository;
    private final AuctionService auctionService;

    @Scheduled(fixedDelay = 60000)
    public void closeExpiredAuctions(){

        //Let's find active auctions that have reached their end time
        List<Auction> expiredAuctions = auctionRepository.findByStatusAndEndTimeLessThanEqual(AuctionStatus.ACTIVE, Instant.now());

        //process each expired auction
        for(Auction auction : expiredAuctions){
            try{
                auctionService.closeAuction(auction.getId());
            } catch (RuntimeException ex){
                //continue processing other auctions if one fails
                log.error("Failed to close auction with ID: {}", auction.getId(), ex);
            }
        }
    }

}
