package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.LaporanDto;
import com.polstat.legalisir.service.LaporanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/laporan")
@RequiredArgsConstructor
@Tag(name = "8. Laporan", description = "Endpoint untuk mengambil data rekapitulasi.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
public class LaporanController {

    private final LaporanService laporanService;

    @Operation(summary = "Lihat Laporan Rekapitulasi", description = "Mengambil data rekap jumlah permohonan dan jumlah selesai berdasarkan periode bulan dan tahun.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Laporan berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = LaporanDto.class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping
    public ResponseEntity<LaporanDto> getLaporan(
            @Parameter(description = "Tahun periode laporan (Contoh: 2025)", required = false)
            @RequestParam(name = "tahun", required = false) Integer tahun,
            @Parameter(description = "Bulan periode laporan (1-12, Contoh: 10)", required = false)
            @RequestParam(name = "bulan", required = false) Integer bulan) {

        if (tahun == null) {
            tahun = LocalDate.now().getYear();
        }
        if (bulan == null) {
            bulan = LocalDate.now().getMonthValue();
        }

        LaporanDto laporan = laporanService.getLaporanLegalisir(tahun, bulan);
        return ResponseEntity.ok(laporan);
    }
}