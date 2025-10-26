package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.TranskripDto;
import com.polstat.legalisir.service.TranskripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transkrip")
@RequiredArgsConstructor
@Tag(name = "6. Data Master Transkrip", description = "Endpoint untuk Petugas/Admin mengelola data master transkrip nilai.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
public class TranskripController {

    private final TranskripService transkripService;

    @Operation(summary = "Lihat Semua Data Transkrip", description = "Mengambil daftar semua transkrip nilai yang terdaftar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar transkrip berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TranskripDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<TranskripDto>> getAllTranskrip() {
        return ResponseEntity.ok(transkripService.getAllTranskrip());
    }

    @Operation(summary = "Lihat Detail Transkrip", description = "Mengambil data transkrip nilai berdasarkan ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data transkrip berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TranskripDto.class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Transkrip tidak ditemukan", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<TranskripDto> getTranskripById(
            @Parameter(description = "ID transkrip") @PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(transkripService.getTranskripById(id));
    }

    @Operation(summary = "Tambah Data Transkrip Baru", description = "Membuat entri transkrip nilai baru dan mengaitkannya ke user (alumni).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transkrip berhasil dibuat",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TranskripDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "User (pemilik) tidak ditemukan", content = @Content)
    })
    @PostMapping
    public ResponseEntity<TranskripDto> createTranskrip(@Valid @RequestBody TranskripDto transkripDto) {
        TranskripDto createdTranskrip = transkripService.createTranskrip(transkripDto);
        return new ResponseEntity<>(createdTranskrip, HttpStatus.CREATED);
    }

    @Operation(summary = "Ubah Data Transkrip", description = "Mengupdate data transkrip nilai yang sudah ada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transkrip berhasil diupdate",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TranskripDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Transkrip atau User (pemilik) tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<TranskripDto> updateTranskrip(
            @Parameter(description = "ID transkrip") @PathVariable(name = "id") Long id,
            @Valid @RequestBody TranskripDto transkripDto) {
        return ResponseEntity.ok(transkripService.updateTranskrip(id, transkripDto));
    }

    @Operation(summary = "Hapus Data Transkrip", description = "Menghapus data transkrip nilai dari sistem.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transkrip berhasil dihapus",
                    content = @Content(schema = @Schema(type = "string", example = "Data Transkrip berhasil dihapus."))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Transkrip tidak ditemukan", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTranskrip(
            @Parameter(description = "ID transkrip") @PathVariable(name = "id") Long id) {
        transkripService.deleteTranskrip(id);
        return ResponseEntity.ok("Data Transkrip berhasil dihapus.");
    }
}