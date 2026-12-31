package com.carddraft.draftsim.drafts.service;

import com.carddraft.draftsim.drafts.model.DraftSession;
import com.carddraft.draftsim.drafts.repository.DraftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DraftService {

    @Autowired
    private DraftRepository draftRepository;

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
//        Integer ratesVersion = restClient.get().uri(".../cards/rates/latest").retrieve().body(Integer.class);
        Integer ratesVersion = 0; // TODO: replace with the line above ^^^
        var session = draftRepository.save(new DraftSession(
                userId,
                setId,
                ratesVersion,
                seed,
                timestamp
        ));

//        restClient.post()
//                .uri(".../users/purchase")
//                .body("userId},{setId},{sessionId},{timestamp}")
//                .retrieve(); // POST to user controller
//        return restClient.get()
//                .uri(".../cards/generate/{userId}/{setId}", userId, setId)
//                .retrieve()
//                .body(new ParameterizedTypeReference<List<OwnedCard>>() {});
        return null;
    }

}
