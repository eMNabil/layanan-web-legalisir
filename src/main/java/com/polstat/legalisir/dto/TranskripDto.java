package com.polstat.legalisir.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class TranskripDto {
    private Long id;
    @NotEmpty
    private String nomorTranskrip;
    @NotEmpty
    private String namaMahasiswa;
    @NotEmpty
    private String tahunLulus;
    private String filePath;

    @NotNull(message = "ID User (Pemilik) tidak boleh kosong")
    private Long userId;

    private String namaPemilik;
}