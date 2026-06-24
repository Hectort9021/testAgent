package com.opencode.calculator.repository;

import com.opencode.calculator.entity.HistoryEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoryRepository extends JpaRepository<HistoryEntity, UUID> {
    List<HistoryEntity> findByUser_IdOrderByCreatedAtDesc(UUID userId);
}
