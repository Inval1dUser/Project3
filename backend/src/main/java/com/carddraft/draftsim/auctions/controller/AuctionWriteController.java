package com.carddraft.draftsim.auctions.controller;


import com.carddraft.draftsim.auctions.dto.AuctionResponse;
import com.carddraft.draftsim.auctions.dto.BidRequest;
import com.carddraft.draftsim.auctions.dto.BidResponse;
import com.carddraft.draftsim.auctions.dto.CreateAuctionRequest;
import com.carddraft.draftsim.auctions.service.AuctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "auctions.writes.enabled", havingValue = "true")
public class AuctionWriteController {

    private final AuctionService auctionService;

    //Let's create a new auction
    @PostMapping
    public ResponseEntity<AuctionResponse> createAuction(
            @Valid @RequestBody CreateAuctionRequest request,
            @AuthenticationPrincipal UUID sellerId){
        requireUserId(sellerId);

        AuctionResponse response = auctionService.createAuction(sellerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{auctionId}/bids")
    public ResponseEntity<BidResponse> placeBid(
            @PathVariable("auctionId") Long auctionId,
            @Valid @RequestBody BidRequest request,
            @AuthenticationPrincipal UUID bidderId){

        requireUserId(bidderId);

        BidResponse response = auctionService.placeBid(auctionId, bidderId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }



    @PostMapping("/{auctionId}/buy-now")
    public ResponseEntity<AuctionResponse> buyNow(@PathVariable("auctionId") Long auctionId, @AuthenticationPrincipal UUID buyerId){
        requireUserId(buyerId);

        return ResponseEntity.ok(auctionService.buyNow(auctionId, buyerId));

    }
    private void requireUserId(UUID userId){
        if(userId == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user is required.");
        }
    }

}
