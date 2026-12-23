package com.resumeiq.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resumeiq.dto.MatchRequest;
import com.resumeiq.dto.MatchResultResponse;
import com.resumeiq.dto.RankRequest;
import com.resumeiq.service.MatchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches")
@Validated
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    public ResponseEntity<MatchResultResponse> match(
            @Valid @RequestBody MatchRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matchService.match(
                        request.resumeId(),
                        request.jobDescriptionId()
                ));
    }

    @PostMapping("/rank")
    public List<MatchResultResponse> rank(
            @Valid @RequestBody RankRequest request
    ) {
        return matchService.rank(
                request.jobDescriptionId(),
                request.resumeIds()
        );
    }

    @GetMapping("/{id}")
    public MatchResultResponse get(@PathVariable UUID id) {
        return matchService.get(id);
    }

    @GetMapping
    public List<MatchResultResponse> getAll() {
        return matchService.getAll();
    }
}
