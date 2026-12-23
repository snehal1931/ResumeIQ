package com.resumeiq.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeiq.entity.ResumeEntity;

public interface ResumeRepository extends JpaRepository<ResumeEntity, UUID> {
}
