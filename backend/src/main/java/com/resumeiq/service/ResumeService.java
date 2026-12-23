package com.resumeiq.service;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.resumeiq.client.NlpClient;
import com.resumeiq.client.NlpDtos.ExtractionResponse;
import com.resumeiq.dto.ResumeResponse;
import com.resumeiq.entity.ExtractedSkillEntity;
import com.resumeiq.entity.ResumeEntity;
import com.resumeiq.exception.BadRequestException;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.repository.ResumeRepository;

@Service
public class ResumeService {
    private static final long MAX_UPLOAD_BYTES = 10 * 1024 * 1024;
    private static final Set<String> SUPPORTED_EXTENSIONS =
            Set.of(".pdf", ".docx");

    private final ResumeRepository resumeRepository;
    private final NlpClient nlpClient;

    public ResumeService(
            ResumeRepository resumeRepository,
            NlpClient nlpClient
    ) {
        this.resumeRepository = resumeRepository;
        this.nlpClient = nlpClient;
    }

    @Transactional
    public ResumeResponse upload(MultipartFile file) {
        validate(file);
        ExtractionResponse extraction = nlpClient.extractResume(file);
        if (extraction.text() == null || extraction.text().isBlank()) {
            throw new BadRequestException(
                    "No extractable resume text was returned"
            );
        }

        ResumeEntity resume = new ResumeEntity(
                file.getOriginalFilename(),
                extraction.text()
        );
        nlpClient.extractSkills(extraction.text()).skills()
                .forEach(skill -> resume.addSkill(
                        new ExtractedSkillEntity(skill)
                ));
        return DtoMapper.toResumeResponse(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public ResumeResponse get(UUID id) {
        return DtoMapper.toResumeResponse(find(id));
    }

    @Transactional
    public void delete(UUID id) {
        resumeRepository.delete(find(id));
    }

    private ResumeEntity find(UUID id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resume was not found"
                ));
    }

    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Resume file is empty");
        }
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            throw new BadRequestException(
                    "Resume exceeds the 10 MB upload limit"
            );
        }
        String filename = file.getOriginalFilename();
        if (filename == null || filename.lastIndexOf('.') < 0) {
            throw new BadRequestException(
                    "Only PDF and DOCX resume files are supported"
            );
        }
        String extension = filename.substring(filename.lastIndexOf('.'))
                .toLowerCase(Locale.ROOT);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException(
                    "Only PDF and DOCX resume files are supported"
            );
        }
    }
}
