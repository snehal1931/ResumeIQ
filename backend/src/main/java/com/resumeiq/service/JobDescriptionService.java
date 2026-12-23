package com.resumeiq.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resumeiq.client.NlpClient;
import com.resumeiq.dto.CreateJobDescriptionRequest;
import com.resumeiq.dto.JobDescriptionResponse;
import com.resumeiq.entity.ExtractedSkillEntity;
import com.resumeiq.entity.JobDescriptionEntity;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.JobDescriptionRepository;

@Service
public class JobDescriptionService {
    private final JobDescriptionRepository repository;
    private final NlpClient nlpClient;

    public JobDescriptionService(
            JobDescriptionRepository repository,
            NlpClient nlpClient
    ) {
        this.repository = repository;
        this.nlpClient = nlpClient;
    }

    @Transactional
    public JobDescriptionResponse create(
            CreateJobDescriptionRequest request
    ) {
        JobDescriptionEntity jobDescription = new JobDescriptionEntity(
                request.title().trim(),
                request.description().trim()
        );
        nlpClient.extractSkills(request.description()).skills()
                .forEach(skill -> jobDescription.addSkill(
                        new ExtractedSkillEntity(skill)
                ));
        return DtoMapper.toJobDescriptionResponse(
                repository.save(jobDescription)
        );
    }

    @Transactional(readOnly = true)
    public JobDescriptionResponse get(UUID id) {
        return DtoMapper.toJobDescriptionResponse(find(id));
    }

    JobDescriptionEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job description was not found"
                ));
    }
}
