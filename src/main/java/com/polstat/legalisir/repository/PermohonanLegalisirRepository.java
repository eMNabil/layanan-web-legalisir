package com.polstat.legalisir.repository;

import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.model.PermohonanLegalisir;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PermohonanLegalisirRepository extends JpaRepository<PermohonanLegalisir, Long> {
    List<PermohonanLegalisir> findByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM PermohonanLegalisir p WHERE p.tanggalPengajuan BETWEEN :start AND :end")
    int countByTanggalPengajuanBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(p) FROM PermohonanLegalisir p WHERE p.status = :status AND p.tanggalPengajuan BETWEEN :start AND :end")
    int countByStatusAndTanggalPengajuanBetween(@Param("status") Enums.StatusPermohonan status, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}