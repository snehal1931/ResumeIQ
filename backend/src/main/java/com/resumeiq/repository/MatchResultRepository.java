package com.resumeiq.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeiq.entity.MatchResultEntity;

public interface MatchResultRepository
        extends JpaRepository<MatchResultEntity, UUID> {
    List<MatchResultEntity> findAllByOrderByCreatedAtDesc();
}
