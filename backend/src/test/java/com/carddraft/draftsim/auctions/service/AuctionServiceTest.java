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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTest {

    @Mock
    private AuctionRepository auctionRepository;

    @Mock
    private BidRepository bidRepository;

    @InjectMocks
    private AuctionService auctionService;

    private Auction auction;
    private final UUID sellerId = UUID.randomUUID();
    private final UUID highestBidderId = UUID.randomUUID();
    private final UUID bidderId = UUID.randomUUID();
    private final UUID ownedCardId = UUID.randomUUID();

    // Creates sample auction data before each test.
    @BeforeEach
    void setUp() {

        auction = new Auction();

        auction.setId(1L);
        auction.setSellerId(sellerId);
        auction.setOwnedCardId(ownedCardId);
        auction.setStartingPrice(10);
        auction.setCurrentBid(20);
        auction.setHighestBidderId(highestBidderId);
        auction.setBuyNowPrice(50);
        auction.setStartTime(Instant.now());
        auction.setEndTime(Instant.now().plusSeconds(3600));
        auction.setStatus(AuctionStatus.ACTIVE);
    }
    // Checks whether active auctions are returned successfully.
    @Test
    void getActiveAuctions_ShouldReturnActiveAuctions() {

        // Arrange
        when(auctionRepository.findByStatusAndEndTimeAfter(
                eq(AuctionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of(auction));

        // Act
        List<AuctionResponse> result = auctionService.getActiveAuctions();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(sellerId, result.get(0).sellerId());
        assertEquals(20, result.get(0).currentBid());
        assertEquals(AuctionStatus.ACTIVE, result.get(0).status());

        // Verify that the repository was called once.
        verify(auctionRepository, times(1))
                .findByStatusAndEndTimeAfter(
                        eq(AuctionStatus.ACTIVE), any(Instant.class));
    }
    // Checks if an empty list is returned when no active auctions exist.
    @Test
    void getActiveAuctions_ShouldReturnEmptyList_WhenNoActiveAuctions() {

        // Arrange
        when(auctionRepository.findByStatusAndEndTimeAfter(
                eq(AuctionStatus.ACTIVE), any(Instant.class)))
                .thenReturn(List.of());

        // Act
        List<AuctionResponse> result = auctionService.getActiveAuctions();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify
        verify(auctionRepository, times(1))
                .findByStatusAndEndTimeAfter(
                        eq(AuctionStatus.ACTIVE), any(Instant.class));
    }
    // Checks if an auction is returned for a valid auction ID.
    @Test
    void getAuctionById_ShouldReturnAuction_WhenAuctionExists() {

        // Arrange
        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        // Act
        AuctionResponse result = auctionService.getAuctionById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(sellerId, result.sellerId());
        assertEquals(ownedCardId, result.ownedCardId());
        assertEquals(10, result.startingPrice());
        assertEquals(20, result.currentBid());
        assertEquals(50, result.buyNowPrice());
        assertEquals(AuctionStatus.ACTIVE, result.status());

        // Verify
        verify(auctionRepository, times(1)).findById(1L);
    }
    // Checks if an exception is thrown when the auction does not exist.
    @Test
    void getAuctionById_ShouldThrowException_WhenAuctionNotFound() {

        // Arrange
        when(auctionRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act and Assert
        AuctionNotFoundException exception = assertThrows(
                AuctionNotFoundException.class,
                () -> auctionService.getAuctionById(999L)
        );

        assertEquals("Auction not found with Id: 999",
                exception.getMessage());

        // Verify
        verify(auctionRepository, times(1)).findById(999L);
    }
    // Checks if bidding history is returned for an existing auction.
    @Test
    void getBidHistory_ShouldReturnBids_WhenAuctionExists() {

        // Arrange
        Bid bid = new Bid();

        bid.setId(1L);
        bid.setAuction(auction);
        bid.setBidderId(highestBidderId);
        bid.setBidAmount(20);
        bid.setBidTime(Instant.now());

        when(auctionRepository.existsById(1L))
                .thenReturn(true);

        when(bidRepository.findByAuctionIdOrderByBidTimeDesc(1L))
                .thenReturn(List.of(bid));

        // Act
        List<BidResponse> result = auctionService.getBidHistory(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(1L, result.get(0).auctionId());
        assertEquals(highestBidderId, result.get(0).bidderId());
        assertEquals(20, result.get(0).bidAmount());
        assertEquals(bid.getBidTime(), result.get(0).bidTime());

        // Verify
        verify(auctionRepository, times(1)).existsById(1L);

        verify(bidRepository, times(1))
                .findByAuctionIdOrderByBidTimeDesc(1L);
    }
    // Checks if an empty list is returned when no bids exist.
    @Test
    void getBidHistory_ShouldReturnEmptyList_WhenNoBidsExist() {

        // Arrange
        when(auctionRepository.existsById(1L))
                .thenReturn(true);

        when(bidRepository.findByAuctionIdOrderByBidTimeDesc(1L))
                .thenReturn(List.of());

        // Act
        List<BidResponse> result = auctionService.getBidHistory(1L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify
        verify(auctionRepository, times(1)).existsById(1L);

        verify(bidRepository, times(1))
                .findByAuctionIdOrderByBidTimeDesc(1L);
    }
    // Checks if an exception is thrown for a nonexistent auction.
    @Test
    void getBidHistory_ShouldThrowException_WhenAuctionNotFound() {

        // Arrange
        when(auctionRepository.existsById(999L))
                .thenReturn(false);

        // Act and Assert
        AuctionNotFoundException exception = assertThrows(
                AuctionNotFoundException.class,
                () -> auctionService.getBidHistory(999L)
        );

        assertEquals("Auction not found with Id: 999",
                exception.getMessage());

        // Verify
        verify(auctionRepository, times(1)).existsById(999L);

        verify(bidRepository, never())
                .findByAuctionIdOrderByBidTimeDesc(anyLong());
    }
    // Creates an auction successfully.
    @Test
    void createAuction_ShouldCreateAuction_WhenRequestIsValid() {

        // Arrange
        CreateAuctionRequest request =
                new CreateAuctionRequest(ownedCardId, 10, 50, 24);

        when(auctionRepository.existsByOwnedCardIdAndStatus(
                ownedCardId, AuctionStatus.ACTIVE)).thenReturn(false);

        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> {
                    Auction savedAuction = invocation.getArgument(0);
                    savedAuction.setId(1L);
                    return savedAuction;
                });

        // Act
        AuctionResponse result =
                auctionService.createAuction(sellerId, request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(sellerId, result.sellerId());
        assertEquals(ownedCardId, result.ownedCardId());
        assertEquals(10, result.startingPrice());
        assertEquals(50, result.buyNowPrice());
        assertEquals(AuctionStatus.ACTIVE, result.status());
        assertNull(result.currentBid());
        assertNull(result.highestBidderId());
        assertNotNull(result.startTime());
        assertEquals(result.startTime().plus(24, ChronoUnit.HOURS),
                result.endTime());

        // Verify
        verify(auctionRepository, times(1)).save(any(Auction.class));
    }


    // Creates an auction without a Buy Now price.
    @Test
    void createAuction_ShouldCreateAuction_WhenBuyNowPriceIsNull() {

        CreateAuctionRequest request =
                new CreateAuctionRequest(ownedCardId, 10, null, 24);

        when(auctionRepository.existsByOwnedCardIdAndStatus(
                ownedCardId, AuctionStatus.ACTIVE)).thenReturn(false);

        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> {
                    Auction savedAuction = invocation.getArgument(0);
                    savedAuction.setId(1L);
                    return savedAuction;
                });

        AuctionResponse result =
                auctionService.createAuction(sellerId, request);

        assertNotNull(result);
        assertNull(result.buyNowPrice());
        assertEquals(10, result.startingPrice());
        assertEquals(AuctionStatus.ACTIVE, result.status());

        verify(auctionRepository).save(any(Auction.class));
    }


    // Rejects a Buy Now price below the starting price.
    @Test
    void createAuction_ShouldThrowException_WhenBuyNowPriceIsLower() {

        CreateAuctionRequest request =
                new CreateAuctionRequest(ownedCardId, 20, 10, 24);

        InvalidAuctionException exception = assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.createAuction(sellerId, request)
        );

        assertEquals(
                "Buy now price must be greater than the starting price.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    // Rejects a Buy Now price equal to the starting price.
    @Test
    void createAuction_ShouldThrowException_WhenPricesAreEqual() {

        CreateAuctionRequest request =
                new CreateAuctionRequest(ownedCardId, 20, 20, 24);

        assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.createAuction(sellerId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    // Prevents duplicate auction listings.
    @Test
    void createAuction_ShouldThrowException_WhenCardAlreadyListed() {

        CreateAuctionRequest request =
                new CreateAuctionRequest(ownedCardId, 10, 50, 24);

        when(auctionRepository.existsByOwnedCardIdAndStatus(
                ownedCardId, AuctionStatus.ACTIVE)).thenReturn(true);

        InvalidAuctionException exception = assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.createAuction(sellerId, request)
        );

        assertEquals("This card is already listed to auction.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
    }
    // Places a valid bid successfully.
    @Test
    void placeBid_ShouldPlaceBid_WhenBidIsValid() {

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        when(bidRepository.save(any(Bid.class)))
                .thenAnswer(invocation -> {
                    Bid savedBid = invocation.getArgument(0);
                    savedBid.setId(1L);
                    savedBid.setBidTime(Instant.now());
                    return savedBid;
                });

        BidResponse result =
                auctionService.placeBid(1L, bidderId, request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.auctionId());
        assertEquals(bidderId, result.bidderId());
        assertEquals(30, result.bidAmount());
        assertNotNull(result.bidTime());

        assertEquals(30, auction.getCurrentBid());
        assertEquals(bidderId, auction.getHighestBidderId());

        verify(auctionRepository).save(auction);
        verify(bidRepository).save(any(Bid.class));
    }


    // Allows the first bid to equal the starting price.
    @Test
    void placeBid_ShouldAcceptFirstBid_WhenEqualToStartingPrice() {

        auction.setCurrentBid(null);
        auction.setHighestBidderId(null);

        BidRequest request = new BidRequest(10);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        when(bidRepository.save(any(Bid.class)))
                .thenAnswer(invocation -> {
                    Bid savedBid = invocation.getArgument(0);
                    savedBid.setId(1L);
                    savedBid.setBidTime(Instant.now());
                    return savedBid;
                });

        BidResponse result =
                auctionService.placeBid(1L, bidderId, request);

        assertNotNull(result);
        assertEquals(10, result.bidAmount());
        assertEquals(bidderId, result.bidderId());
        assertEquals(10, auction.getCurrentBid());

        verify(auctionRepository).save(auction);
        verify(bidRepository).save(any(Bid.class));
    }


    //  Rejects a bid on a nonexistent auction.
    @Test
    void placeBid_ShouldThrowException_WhenAuctionNotFound() {

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                AuctionNotFoundException.class,
                () -> auctionService.placeBid(999L, bidderId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Prevents sellers from bidding on their own auctions.
    @Test
    void placeBid_ShouldThrowException_WhenSellerPlacesBid() {

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidBidException exception = assertThrows(
                InvalidBidException.class,
                () -> auctionService.placeBid(1L, sellerId, request)
        );

        assertEquals("You cannot bid on your own auction.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Rejects a bid below the starting price.
    @Test
    void placeBid_ShouldThrowException_WhenBidBelowStartingPrice() {

        auction.setCurrentBid(null);
        auction.setHighestBidderId(null);

        BidRequest request = new BidRequest(5);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidBidException exception = assertThrows(
                InvalidBidException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        assertEquals("Bid must be at least the starting price.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Rejects a bid lower than the current bid.
    @Test
    void placeBid_ShouldThrowException_WhenBidBelowCurrentBid() {

        BidRequest request = new BidRequest(15);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidBidException exception = assertThrows(
                InvalidBidException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        assertEquals("Bid must be higher than the current bid.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Rejects a bid equal to the current bid.
    @Test
    void placeBid_ShouldThrowException_WhenBidEqualsCurrentBid() {

        BidRequest request = new BidRequest(20);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                InvalidBidException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Rejects a bid on a sold auction.
    @Test
    void placeBid_ShouldThrowException_WhenAuctionIsSold() {

        auction.setStatus(AuctionStatus.SOLD);

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionClosedException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    //  Rejects a bid after the auction end time.
    @Test
    void placeBid_ShouldThrowException_WhenAuctionTimeExpired() {

        auction.setEndTime(Instant.now().minusSeconds(60));

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionClosedException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }


    // Rejects a bid on a cancelled auction.
    @Test
    void placeBid_ShouldThrowException_WhenAuctionIsCancelled() {

        auction.setStatus(AuctionStatus.CANCELLED);

        BidRequest request = new BidRequest(30);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionClosedException.class,
                () -> auctionService.placeBid(1L, bidderId, request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
        verify(bidRepository, never()).save(any(Bid.class));
    }
    //  Rejects purchasing a nonexistent auction.
    @Test
    void buyNow_ShouldThrowException_WhenAuctionNotFound() {

        when(auctionRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                AuctionNotFoundException.class,
                () -> auctionService.buyNow(999L, bidderId)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Prevents sellers from buying their own cards.
    @Test
    void buyNow_ShouldThrowException_WhenBuyerIsSeller() {

        auction.setCurrentBid(null);
        auction.setHighestBidderId(null);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidAuctionException exception = assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.buyNow(1L, sellerId)
        );

        assertEquals("You cannot buy your own card.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Rejects purchase when Buy Now is unavailable.
    @Test
    void buyNow_ShouldThrowException_WhenBuyNowPriceIsNull() {

        auction.setBuyNowPrice(null);
        auction.setCurrentBid(null);
        auction.setHighestBidderId(null);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidAuctionException exception = assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.buyNow(1L, bidderId)
        );

        assertEquals("Buy now is not available for this auction.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Rejects Buy Now after bidding has started.
    @Test
    void buyNow_ShouldThrowException_WhenBiddingHasStarted() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        InvalidAuctionException exception = assertThrows(
                InvalidAuctionException.class,
                () -> auctionService.buyNow(1L, bidderId)
        );

        assertEquals("Buy now is closed because bidding has already started.",
                exception.getMessage());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Rejects Buy Now on an already sold auction.
    @Test
    void buyNow_ShouldThrowException_WhenAuctionIsSold() {

        auction.setStatus(AuctionStatus.SOLD);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionClosedException.class,
                () -> auctionService.buyNow(1L, bidderId)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Rejects Buy Now after the auction end time.
    @Test
    void buyNow_ShouldThrowException_WhenAuctionTimeExpired() {

        auction.setEndTime(Instant.now().minusSeconds(60));

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionClosedException.class,
                () -> auctionService.buyNow(1L, bidderId)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Prevents a sale until payment integration is complete.
    @Test
    void buyNow_ShouldNotSellCard_WhenPaymentIntegrationIsPending() {

        auction.setCurrentBid(null);
        auction.setHighestBidderId(null);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                UnsupportedOperationException.class,
                () -> auctionService.buyNow(1L, bidderId)
        );

        assertEquals(AuctionStatus.ACTIVE, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }
    //  Rejects closing a nonexistent auction.
    @Test
    void closeAuction_ShouldThrowException_WhenAuctionNotFound() {

        when(auctionRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                AuctionNotFoundException.class,
                () -> auctionService.closeAuction(999L)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Skips an already sold auction.
    @Test
    void closeAuction_ShouldSkip_WhenAuctionIsSold() {

        auction.setStatus(AuctionStatus.SOLD);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertDoesNotThrow(
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.SOLD, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Skips an already expired auction.
    @Test
    void closeAuction_ShouldSkip_WhenAuctionIsExpired() {

        auction.setStatus(AuctionStatus.EXPIRED);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertDoesNotThrow(
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.EXPIRED, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Skips a cancelled auction.
    @Test
    void closeAuction_ShouldSkip_WhenAuctionIsCancelled() {

        auction.setStatus(AuctionStatus.CANCELLED);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertDoesNotThrow(
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.CANCELLED, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Prevents closing an auction before its end time.
    @Test
    void closeAuction_ShouldSkip_WhenAuctionHasNotEnded() {

        auction.setEndTime(Instant.now().plusSeconds(3600));

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertDoesNotThrow(
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.ACTIVE, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Prevents settlement until credit integration is complete.
    @Test
    void closeAuction_ShouldNotSettle_WhenPaymentIntegrationIsPending() {

        auction.setEndTime(Instant.now().minusSeconds(60));
        auction.setHighestBidderId(highestBidderId);
        auction.setCurrentBid(20);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                UnsupportedOperationException.class,
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.ACTIVE, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }


    //  Prevents closing an unsold auction before card integration.
    @Test
    void closeAuction_ShouldNotExpire_WhenCardIntegrationIsPending() {

        auction.setEndTime(Instant.now().minusSeconds(60));
        auction.setHighestBidderId(null);
        auction.setCurrentBid(null);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                UnsupportedOperationException.class,
                () -> auctionService.closeAuction(1L)
        );

        assertEquals(AuctionStatus.ACTIVE, auction.getStatus());

        verify(auctionRepository, never()).save(any(Auction.class));
    }

}