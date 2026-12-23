package com.resumeiq.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeiq.entity.JobDescriptionEntity;

public interface JobDescriptionRepository
        extends JpaRepository<JobDescriptionEntity, UUID> {
}
