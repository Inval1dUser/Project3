package com.carddraft.draftsim.drafts.service;

import com.carddraft.draftsim.drafts.model.DraftSession;
import com.carddraft.draftsim.drafts.repository.DraftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public DraftSession addDraftSession(DraftSession draftSession) {
        return draftRepository.save(draftSession);
    }

}
