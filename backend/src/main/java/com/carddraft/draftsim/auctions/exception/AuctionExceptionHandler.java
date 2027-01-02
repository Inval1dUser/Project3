package com.carddraft.draftsim.auctions.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(basePackages ="com.carddraft.draftsim.auctions.controller")
public class AuctionExceptionHandler {

//    public ResponseEntity<Map<String, Object>> handleAuctionNotFound(AuctionNotFoundException e){
//        return buildErrorResponse(HttpsStatus.Not_Found, e.getMessage());
//    }
}
