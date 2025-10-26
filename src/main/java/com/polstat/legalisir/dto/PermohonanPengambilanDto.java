package com.polstat.legalisir.dto;

import com.polstat.legalisir.model.Enums;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PermohonanPengambilanDto {
    private Long id;
    private Long userId;
    private String namaPemohon;
    private LocalDateTime tanggalPengajuan;
    private Enums.JenisDokumen jenisDokumen;
    private Enums.MetodePengambilan metodePengambilan;
    private Enums.StatusPermohonan status;
    private String suratKuasaPath;
    private String alamatPengiriman;
    private String nomorResi;
    private String nomorDokumen;
}