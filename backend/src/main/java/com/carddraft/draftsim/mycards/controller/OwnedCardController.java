package com.carddraft.draftsim.mycards.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carddraft.draftsim.mycards.dto.MyCardResponse;
import com.carddraft.draftsim.mycards.service.OwnedCardService;

@RequestMapping("/mycards")
@RestController
public class OwnedCardController {

    OwnedCardService ownedCardService;

    @GetMapping
    public ResponseEntity<List<MyCardResponse>> getAllMyCards(){
        return ResponseEntity.ok(ownedCardService.getAllOwnedCards());
    }
    
}
