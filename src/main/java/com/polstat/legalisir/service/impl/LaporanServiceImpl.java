package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.LaporanDto;
import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.repository.PermohonanLegalisirRepository;
import com.polstat.legalisir.service.LaporanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class LaporanServiceImpl implements LaporanService {

    private final PermohonanLegalisirRepository permohonanRepository;

    @Override
    public LaporanDto getLaporanLegalisir(int tahun, int bulan) {
        YearMonth yearMonth = YearMonth.of(tahun, bulan);
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        String periode = String.format("%d-%02d", tahun, bulan);

        int jumlahPermohonan = permohonanRepository.countByTanggalPengajuanBetween(startOfMonth, endOfMonth);
        int jumlahSelesai = permohonanRepository.countByStatusAndTanggalPengajuanBetween(
                Enums.StatusPermohonan.SELESAI,
                startOfMonth,
                endOfMonth
        );

        return LaporanDto.builder()
                .periode(periode)
                .jumlahPermohonan(jumlahPermohonan)
                .jumlahSelesai(jumlahSelesai)
                .build();
    }
}