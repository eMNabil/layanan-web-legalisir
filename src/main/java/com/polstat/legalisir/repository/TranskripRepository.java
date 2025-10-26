package com.polstat.legalisir.repository;

import com.polstat.legalisir.model.Transkrip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TranskripRepository extends JpaRepository<Transkrip, Long> {
    Optional<Transkrip> findByUserId(Long userId);
}