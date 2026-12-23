package com.resumeiq.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resumeiq.client.NlpClient;
import com.resumeiq.client.NlpDtos.MatchResponse;
import com.resumeiq.client.NlpDtos.RankResponse;
import com.resumeiq.client.NlpDtos.ResumeInput;
import com.resumeiq.dto.MatchResultResponse;
import com.resumeiq.entity.JobDescriptionEntity;
import com.resumeiq.entity.MatchResultEntity;
import com.resumeiq.entity.ResumeEntity;
import com.resumeiq.exception.BadRequestException;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.MatchResultRepository;
import com.resumeiq.repository.ResumeRepository;

@Service
public class MatchService {
    private final ResumeRepository resumeRepository;
    private final JobDescriptionService jobDescriptionService;
    private final MatchResultRepository matchResultRepository;
    private final NlpClient nlpClient;

    public MatchService(
            ResumeRepository resumeRepository,
            JobDescriptionService jobDescriptionService,
            MatchResultRepository matchResultRepository,
            NlpClient nlpClient
    ) {
        this.resumeRepository = resumeRepository;
        this.jobDescriptionService = jobDescriptionService;
        this.matchResultRepository = matchResultRepository;
        this.nlpClient = nlpClient;
    }

    @Transactional
    public MatchResultResponse match(UUID resumeId, UUID jobDescriptionId) {
        ResumeEntity resume = findResume(resumeId);
        JobDescriptionEntity jobDescription =
                jobDescriptionService.find(jobDescriptionId);
        MatchResponse response = nlpClient.match(
                resume.getExtractedText(),
                jobDescription.getDescription()
        );
        MatchResultEntity saved = matchResultRepository.save(
                createEntity(resume, jobDescription, response, null)
        );
        return DtoMapper.toMatchResultResponse(saved);
    }

    @Transactional
    public List<MatchResultResponse> rank(
            UUID jobDescriptionId,
            List<UUID> resumeIds
    ) {
        if (resumeIds == null || resumeIds.isEmpty()) {
            throw new BadRequestException("At least one resume is required");
        }
        JobDescriptionEntity jobDescription =
                jobDescriptionService.find(jobDescriptionId);
        Map<UUID, ResumeEntity> resumes = new HashMap<>();
        resumeIds.forEach(id -> resumes.put(id, findResume(id)));

        List<ResumeInput> inputs = resumeIds.stream()
                .map(id -> new ResumeInput(
                        id.toString(),
                        resumes.get(id).getExtractedText()
                ))
                .toList();
        RankResponse response = nlpClient.rank(
                jobDescription.getDescription(),
                inputs
        );

        return response.rankedResumes().stream()
                .map(ranked -> {
                    UUID resumeId = UUID.fromString(ranked.resumeId());
                    ResumeEntity resume = resumes.get(resumeId);
                    MatchResultEntity saved = matchResultRepository.save(
                            createEntity(
                                    resume,
                                    jobDescription,
                                    new MatchResponse(
                                            ranked.overallMatchScore(),
                                            ranked.componentScores()
                                                    .getOrDefault(
                                                            "tfidf_similarity",
                                                            0.0
                                                    ),
                                            ranked.componentScores()
                                                    .getOrDefault(
                                                            "skill_coverage",
                                                            0.0
                                                    ),
                                            ranked.matchedSkills(),
                                            ranked.missingSkills(),
                                            ranked.componentScores(),
                                            ranked.explanation()
                                    ),
                                    ranked.rank()
                            )
                    );
                    return DtoMapper.toMatchResultResponse(saved);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchResultResponse get(UUID id) {
        return DtoMapper.toMatchResultResponse(
                matchResultRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Match result was not found"
                        ))
        );
    }

    @Transactional(readOnly = true)
    public List<MatchResultResponse> getAll() {
        return matchResultRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(DtoMapper::toMatchResultResponse)
                .toList();
    }

    private ResumeEntity findResume(UUID id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resume was not found"
                ));
    }

    private MatchResultEntity createEntity(
            ResumeEntity resume,
            JobDescriptionEntity jobDescription,
            MatchResponse response,
            Integer rank
    ) {
        return new MatchResultEntity(
                resume,
                jobDescription,
                response.overallMatchScore(),
                response.textSimilarityScore(),
                response.skillCoveragePercentage(),
                response.matchedSkills() == null
                        ? java.util.Collections.emptySet()
                        : new java.util.LinkedHashSet<>(response.matchedSkills()),
                response.missingSkills() == null
                        ? java.util.Collections.emptySet()
                        : new java.util.LinkedHashSet<>(response.missingSkills()),
                response.explanation(),
                rank
        );
    }
}
