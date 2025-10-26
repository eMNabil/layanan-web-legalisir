package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.LaporanDto;

public interface LaporanService {
    LaporanDto getLaporanLegalisir(int tahun, int bulan);
}