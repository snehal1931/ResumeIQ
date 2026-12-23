package com.resumeiq.client;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import com.resumeiq.client.NlpDtos.ExtractionResponse;
import com.resumeiq.client.NlpDtos.MatchResponse;
import com.resumeiq.client.NlpDtos.RankRequest;
import com.resumeiq.client.NlpDtos.RankResponse;
import com.resumeiq.client.NlpDtos.ResumeInput;
import com.resumeiq.client.NlpDtos.SkillsResponse;
import com.resumeiq.exception.NlpServiceException;

@Component
public class PythonNlpClient implements NlpClient {
    private final RestClient restClient;

    public PythonNlpClient(RestClient nlpRestClient) {
        this.restClient = nlpRestClient;
    }

    @Override
    public ExtractionResponse extractResume(MultipartFile file) {
        try {
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            MediaType contentType = file.getContentType() == null
                    ? MediaType.APPLICATION_OCTET_STREAM
                    : MediaType.parseMediaType(file.getContentType());
            builder.part("file", file.getBytes())
                    .filename(file.getOriginalFilename())
                    .contentType(contentType);

            return restClient.post()
                    .uri("/extract-upload")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(builder.build())
                    .retrieve()
                    .body(ExtractionResponse.class);
        } catch (IOException | RestClientException exception) {
            throw new NlpServiceException(
                    "The Python NLP extraction service is unavailable",
                    exception
            );
        }
    }

    @Override
    public SkillsResponse extractSkills(String text) {
        return callPost("/skills", Map.of("text", text), SkillsResponse.class);
    }

    @Override
    public MatchResponse match(String resumeText, String jobDescription) {
        return callPost(
                "/match",
                Map.of(
                        "resume_text", resumeText,
                        "job_description", jobDescription
                ),
                MatchResponse.class
        );
    }

    @Override
    public RankResponse rank(
            String jobDescription,
            List<ResumeInput> resumes
    ) {
        return callPost(
                "/rank",
                new RankRequest(jobDescription, resumes),
                RankResponse.class
        );
    }

    private <T> T callPost(String uri, Object body, Class<T> responseType) {
        try {
            return restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(responseType);
        } catch (RestClientException exception) {
            throw new NlpServiceException(
                    "The Python NLP service is unavailable",
                    exception
            );
        }
    }
}
