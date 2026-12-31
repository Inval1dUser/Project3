package com.carddraft.draftsim.mycards.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carddraft.draftsim.mycards.dto.MyCardResponse;
import com.carddraft.draftsim.mycards.service.OwnedCardService;

@RestController
@RequestMapping("/mycards")
public class OwnedCardController {

    private final OwnedCardService ownedCardService;

    public OwnedCardController(OwnedCardService ownedCardService) {
        this.ownedCardService = ownedCardService;
    }

    @GetMapping
    public ResponseEntity<List<MyCardResponse>> getAllMyCards(Principal principal) {
        return ResponseEntity.ok(ownedCardService.getAllOwnedCards(principal.getName()));
    }
}
