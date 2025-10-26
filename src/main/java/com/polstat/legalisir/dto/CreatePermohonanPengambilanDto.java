package com.polstat.legalisir.dto;

import com.polstat.legalisir.model.Enums;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePermohonanPengambilanDto {

    @NotNull(message = "Jenis Dokumen tidak boleh kosong")
    private Enums.JenisDokumen jenisDokumen;

    @NotNull(message = "Metode Pengambilan tidak boleh kosong")
    private Enums.MetodePengambilan metodePengambilan;

    private String suratKuasaPath;
    private String alamatPengiriman;
}