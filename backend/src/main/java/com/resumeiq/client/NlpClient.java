package com.resumeiq.client;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.resumeiq.client.NlpDtos.ExtractionResponse;
import com.resumeiq.client.NlpDtos.MatchResponse;
import com.resumeiq.client.NlpDtos.RankResponse;
import com.resumeiq.client.NlpDtos.ResumeInput;
import com.resumeiq.client.NlpDtos.SkillsResponse;

public interface NlpClient {
    ExtractionResponse extractResume(MultipartFile file);

    SkillsResponse extractSkills(String text);

    MatchResponse match(String resumeText, String jobDescription);

    RankResponse rank(String jobDescription, List<ResumeInput> resumes);
}
