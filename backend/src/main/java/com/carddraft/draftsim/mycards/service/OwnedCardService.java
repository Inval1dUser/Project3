package com.carddraft.draftsim.mycards.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;

import com.carddraft.draftsim.mycards.dto.MyCardResponse;
import com.carddraft.draftsim.mycards.repository.OwnedCardRepository;

public class OwnedCardService {

    OwnedCardRepository repository;

    String username = SecurityContextHolder
        .getContext()
        .getAuthentication()
        .getName();

    public List<MyCardResponse> getAllOwnedCards(){
        return repository.getMyCardsByUsername(username).stream()
        .map(
            row -> new MyCardResponse(row.getOwnerId(), row.getCardId(), row.getName(),
            row.getImageUrl(), row.getRarity(), row.getCardType(), row.getSellValue(), row.getAcquiredAt())
        ).toList();
    }
}
