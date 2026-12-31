package com.carddraft.draftsim.mycards.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carddraft.draftsim.mycards.dto.MyCardResponse;
import com.carddraft.draftsim.mycards.repository.OwnedCardRepository;

@Service
public class OwnedCardService {

    private final OwnedCardRepository repository;

    public OwnedCardService(OwnedCardRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MyCardResponse> getAllOwnedCards(String username) {
        return repository.getMyCardsByUsername(username).stream()
                .map(row -> new MyCardResponse(
                        row.getOwnerId(), row.getCardId(), row.getName(), row.getImageUrl(),
                        row.getRarity(), row.getCardType(), row.getSellValue(), row.getAcquiredAt(),
                        row.getOwnedCardId()))
                .toList();
    }
}
