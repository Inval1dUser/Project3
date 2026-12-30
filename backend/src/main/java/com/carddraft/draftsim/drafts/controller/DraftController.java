package com.carddraft.draftsim.drafts.controller;

import com.carddraft.draftsim.drafts.model.DraftSession;
import com.carddraft.draftsim.drafts.service.DraftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/drafts")
@RestController
public class DraftController {

    @Autowired
    private DraftService draftService;

    @GetMapping
    public ResponseEntity<List<DraftSession>> getAllDraftSessions() {
        var data = draftService.getAllDraftSessions();
        return ResponseEntity.ok(data);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DraftSession> getDraftSessionById(@PathVariable("uuid") UUID uuid) {
        var data = draftService.getDraftSessionById(uuid);
        return ResponseEntity.ok(data);
    }

    @PostMapping("/{setId}")
    public ResponseEntity<List<OwnedCard>> createDraftSession(@RequestBody User user, @PathVariable("setId") Long setId) {
        var data = draftService.createDraftSession(user.getId(), setId);
        return new ResponseEntity<>(data, HttpStatus.CREATED);
    }

}
