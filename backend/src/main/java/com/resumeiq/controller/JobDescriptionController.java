package com.resumeiq.controller;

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

import com.resumeiq.dto.CreateJobDescriptionRequest;
import com.resumeiq.dto.JobDescriptionResponse;
import com.resumeiq.service.JobDescriptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/job-descriptions")
@Validated
public class JobDescriptionController {
    private final JobDescriptionService service;

    public JobDescriptionController(JobDescriptionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobDescriptionResponse> create(
            @Valid @RequestBody CreateJobDescriptionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping("/{id}")
    public JobDescriptionResponse get(@PathVariable UUID id) {
        return service.get(id);
    }
}
