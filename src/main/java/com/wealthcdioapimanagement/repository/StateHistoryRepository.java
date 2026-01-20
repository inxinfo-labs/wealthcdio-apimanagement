package com.wealthcdioapimanagement.repository;

import com.wealthcdioapimanagement.entity.StateHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StateHistoryRepository extends JpaRepository<StateHistory, Long> {
    List<StateHistory> findByIntersectionId(Long intersectionId);
}