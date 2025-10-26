package com.polstat.legalisir.repository;

import com.polstat.legalisir.model.Ijazah;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IjazahRepository extends JpaRepository<Ijazah, Long> {
    Optional<Ijazah> findByUserId(Long userId);
}