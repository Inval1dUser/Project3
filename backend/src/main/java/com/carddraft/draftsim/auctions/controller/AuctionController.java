package com.carddraft.draftsim.auctions.controller;

import com.carddraft.draftsim.auctions.dto.AuctionResponse;
import com.carddraft.draftsim.auctions.dto.BidResponse;
import com.carddraft.draftsim.auctions.service.AuctionService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {
    private final AuctionService auctionService;

    @GetMapping
    public ResponseEntity<List<AuctionResponse>> getActiveAuctions(){
        return ResponseEntity.ok(auctionService.getActiveAuctions());
    }

    @GetMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> getAuctionById(
            @PathVariable("auctionId") Long auctionId){
        return ResponseEntity.ok(auctionService.getAuctionById(auctionId));
    }

    @GetMapping("/{auctionId}/bids")
    public ResponseEntity<List<BidResponse>> getBidHistory(@PathVariable("auctionId") Long auctionId){
        return ResponseEntity.ok(auctionService.getBidHistory(auctionId));
    }


}
