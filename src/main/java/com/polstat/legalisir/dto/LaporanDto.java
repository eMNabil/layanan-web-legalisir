package com.polstat.legalisir.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaporanDto {
    private String periode;
    private int jumlahPermohonan;
    private int jumlahSelesai;
}