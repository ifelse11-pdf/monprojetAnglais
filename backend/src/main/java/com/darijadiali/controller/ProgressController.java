package com.darijadiali.controller;

import com.darijadiali.dto.ProgressDtos.*;
import com.darijadiali.model.AppUser;
import com.darijadiali.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @GetMapping("/progress")
    public ProgressOverview overview(@AuthenticationPrincipal AppUser user) {
        return progressService.overview(user);
    }

    /** Public : un visiteur non connecte peut reviser, mais sa maitrise n'est pas enregistree. */
    @GetMapping("/review/deck")
    public List<DeckCard> deck(@RequestParam(defaultValue = "10") int limit,
                               @AuthenticationPrincipal AppUser user) {
        return progressService.deck(user, Math.max(1, Math.min(limit, 30)));
    }

    @PutMapping("/review/phrases/{phraseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setMastery(@PathVariable Long phraseId,
                           @RequestBody MasteryRequest request,
                           @AuthenticationPrincipal AppUser user) {
        progressService.setMastery(user, phraseId, request.mastered());
    }
}
