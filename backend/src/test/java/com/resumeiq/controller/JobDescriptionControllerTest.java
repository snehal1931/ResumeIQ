package com.resumeiq.controller;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.resumeiq.dto.CreateJobDescriptionRequest;
import com.resumeiq.dto.JobDescriptionResponse;
import com.resumeiq.service.JobDescriptionService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobDescriptionController.class)
class JobDescriptionControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobDescriptionService service;

    @Test
    void createsJobDescription() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.create(any(CreateJobDescriptionRequest.class)))
                .thenReturn(new JobDescriptionResponse(
                        id,
                        "Backend Engineer",
                        "Python and SQL",
                        Instant.now()
                ));

        mockMvc.perform(post("/api/job-descriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Backend Engineer",
                                  "description": "Python and SQL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Backend Engineer"));
    }
}
