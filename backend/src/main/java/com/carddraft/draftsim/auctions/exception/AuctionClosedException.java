package com.carddraft.draftsim.auctions.exception;

public class AuctionClosedException extends RuntimeException{

    public AuctionClosedException(Long auctionId){
        super("Auction with ID " + auctionId + " is already closed.");
    }
}
