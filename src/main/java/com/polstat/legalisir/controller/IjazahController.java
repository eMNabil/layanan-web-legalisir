package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.IjazahDto;
import com.polstat.legalisir.service.IjazahService;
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
@RequestMapping("/api/ijazah")
@RequiredArgsConstructor
@Tag(name = "5. Data Master Ijazah", description = "Endpoint untuk Petugas/Admin mengelola data master ijazah.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
public class IjazahController {

    private final IjazahService ijazahService;

    @Operation(summary = "Lihat Semua Data Ijazah", description = "Mengambil daftar semua ijazah yang terdaftar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar ijazah berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = IjazahDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<IjazahDto>> getAllIjazah() {
        return ResponseEntity.ok(ijazahService.getAllIjazah());
    }

    @Operation(summary = "Lihat Detail Ijazah", description = "Mengambil data ijazah berdasarkan ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data ijazah berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = IjazahDto.class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ijazah tidak ditemukan", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<IjazahDto> getIjazahById(
            @Parameter(description = "ID ijazah") @PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(ijazahService.getIjazahById(id));
    }

    @Operation(summary = "Tambah Data Ijazah Baru", description = "Membuat entri ijazah baru dan mengaitkannya ke user (alumni).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ijazah berhasil dibuat",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = IjazahDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "User (pemilik) tidak ditemukan", content = @Content)
    })
    @PostMapping
    public ResponseEntity<IjazahDto> createIjazah(@Valid @RequestBody IjazahDto ijazahDto) {
        IjazahDto createdIjazah = ijazahService.createIjazah(ijazahDto);
        return new ResponseEntity<>(createdIjazah, HttpStatus.CREATED);
    }

    @Operation(summary = "Ubah Data Ijazah", description = "Mengupdate data ijazah yang sudah ada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ijazah berhasil diupdate",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = IjazahDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ijazah atau User (pemilik) tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<IjazahDto> updateIjazah(
            @Parameter(description = "ID ijazah") @PathVariable(name = "id") Long id,
            @Valid @RequestBody IjazahDto ijazahDto) {
        return ResponseEntity.ok(ijazahService.updateIjazah(id, ijazahDto));
    }

    @Operation(summary = "Hapus Data Ijazah", description = "Menghapus data ijazah dari sistem.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ijazah berhasil dihapus",
                    content = @Content(schema = @Schema(type = "string", example = "Data Ijazah berhasil dihapus."))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ijazah tidak ditemukan", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIjazah(
            @Parameter(description = "ID ijazah") @PathVariable(name = "id") Long id) {
        ijazahService.deleteIjazah(id);
        return ResponseEntity.ok("Data Ijazah berhasil dihapus.");
    }
}