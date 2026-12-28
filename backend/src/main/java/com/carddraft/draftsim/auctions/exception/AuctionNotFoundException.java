package com.carddraft.draftsim.auctions.exception;

public class AuctionNotFoundException extends RuntimeException{
    public AuctionNotFoundException(Long auctionId){
        super("Auction not found with Id: " + auctionId);
    }
}
