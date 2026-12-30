package com.carddraft.draftsim.drafts.service;

import com.carddraft.draftsim.drafts.model.DraftSession;
import com.carddraft.draftsim.drafts.repository.DraftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DraftService {

    @Autowired
    private DraftRepository draftRepository;
    @Autowired
    private CardService cardService;
    @Autowired
    private UserService userService;

    public List<DraftSession> getAllDraftSessions() {
        return draftRepository.findAll();
    }

    public DraftSession getDraftSessionById(UUID uuid) {
        return draftRepository.findById(uuid)
                .orElseThrow(() -> new RuntimeException("failed to find draft session with UUID: " + uuid));
    }

    public List<OwnedCard> createDraftSession(UUID userId, Long setId) {

        Instant timestamp = Instant.now();
        Long seed = timestamp.toEpochMilli();
        var session = draftRepository.save(new DraftSession(
                userId,
                setId,
                cardService.getLatestRatesVersion(),
                seed,
                timestamp
        ));

        userService.purchasePack(userId, setId, session.getId(), timestamp); // records a purchase transaction
        return cardService.generatePack(userId, session); // returns list of cards
    }

}
