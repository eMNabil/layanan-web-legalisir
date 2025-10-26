package com.polstat.legalisir.repository;

import com.polstat.legalisir.model.PermohonanPengambilanIjazah;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermohonanPengambilanIjazahRepository extends JpaRepository<PermohonanPengambilanIjazah, Long> {

    List<PermohonanPengambilanIjazah> findAllByUserId(Long userId);
}