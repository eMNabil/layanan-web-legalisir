package com.polstat.legalisir.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IjazahDto {
    private Long id;

    @NotEmpty(message = "Nomor Ijazah tidak boleh kosong")
    private String nomorIjazah;

    @NotEmpty(message = "Nama Mahasiswa tidak boleh kosong")
    private String namaMahasiswa;

    @NotEmpty(message = "Tahun Lulus tidak boleh kosong")
    private String tahunLulus;

    private String filePath;

    @NotNull(message = "ID User (Pemilik) tidak boleh kosong")
    private Long userId;

    private String namaPemilik;
}