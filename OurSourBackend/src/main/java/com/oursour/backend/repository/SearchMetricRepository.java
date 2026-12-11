package com.oursour.backend.repository;

import com.oursour.backend.model.SearchMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SearchMetricRepository extends JpaRepository<SearchMetric, Long> {
    Optional<SearchMetric> findByTermIgnoreCaseAndType(String term, String type);
    List<SearchMetric> findByTypeOrderByCountDesc(String type);
}
