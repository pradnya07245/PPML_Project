
package com.ppml.ppml_system.repository;

import com.ppml.ppml_system.entity.HeartDiseasePredictionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HeartDiseasePredictionHistoryRepository
        extends JpaRepository<HeartDiseasePredictionHistory, Long> {

    List<HeartDiseasePredictionHistory> findAllByOrderByCreatedAtDesc();
}
