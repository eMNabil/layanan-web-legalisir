package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.CreatePermohonanLegalisirDto;
import com.polstat.legalisir.dto.LegalisirSelesaiDto;
import com.polstat.legalisir.dto.PermohonanLegalisirDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.service.LegalisirService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/legalisir")
@RequiredArgsConstructor
@Tag(name = "3. Legalisir", description = "Alur proses pengajuan dan pemrosesan legalisir.")
@SecurityRequirement(name = "bearerAuth")
public class LegalisirController {

    private final LegalisirService legalisirService;

    @Operation(summary = "Alumni Mengajukan Legalisir Baru",
            description = "Membuat permohonan legalisir baru. Sistem akan otomatis memvalidasi kepemilikan dokumen.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Permohonan berhasil dibuat",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanLegalisirDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Misal: Alamat kosong saat memilih POS)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Role bukan ALUMNI)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Data Ijazah/Transkrip milik user tidak ditemukan", content = @Content)
    })
    @PostMapping
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<PermohonanLegalisirDto> createPermohonan(
            @Valid @RequestBody CreatePermohonanLegalisirDto createDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        PermohonanLegalisirDto permohonan = legalisirService.createPermohonan(user, createDto);
        return new ResponseEntity<>(permohonan, HttpStatus.CREATED);
    }

    @Operation(summary = "Alumni Melihat Status Permohonannya",
            description = "Mengambil daftar semua permohonan legalisir milik user dengan ID tertentu. Alumni hanya bisa akses ID miliknya.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar permohonan berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanLegalisirDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Alumni mencoba akses ID lain)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User tidak ditemukan", content = @Content)
    })
    @GetMapping("/user/{id}")
    @PreAuthorize("hasAnyRole('ALUMNI', 'PETUGAS', 'ADMIN')")
    public ResponseEntity<List<PermohonanLegalisirDto>> getPermohonanByUser(
            @Parameter(description = "ID user alumni") @PathVariable(name = "id") Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        if (currentUser.getRole() == Enums.Role.ALUMNI && !currentUser.getId().equals(userId)) {
            throw new LegalisirException(HttpStatus.FORBIDDEN, "Anda tidak memiliki akses ke data ini.");
        }
        List<PermohonanLegalisirDto> permohonans = legalisirService.getPermohonanByUserId(userId);
        return ResponseEntity.ok(permohonans);
    }

    @Operation(summary = "(Petugas/Admin) Melihat Semua Permohonan",
            description = "Mengambil daftar semua permohonan legalisir yang ada di sistem.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar permohonan berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanLegalisirDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Role tidak diizinkan)", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<List<PermohonanLegalisirDto>> getAllPermohonan() {
        return ResponseEntity.ok(legalisirService.getAllPermohonan());
    }

    @Operation(summary = "(Petugas/Admin) Verifikasi Permohonan",
            description = "Mengubah status permohonan menjadi 'DIVERIFIKASI'.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status berhasil diubah",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanLegalisirDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Status awal bukan DIAJUKAN)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Permohonan tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}/verifikasi")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PermohonanLegalisirDto> verifikasiPermohonan(
            @Parameter(description = "ID permohonan legalisir") @PathVariable(name = "id") Long permohonanId) {
        PermohonanLegalisirDto permohonan = legalisirService.verifikasiPermohonan(permohonanId);
        return ResponseEntity.ok(permohonan);
    }

    @Operation(summary = "(Petugas/Admin) Proses Permohonan",
            description = "Mengubah status permohonan menjadi 'DIPROSES'.")
    @ApiResponses(value = { /* Mirip dengan /verifikasi */ })
    @PutMapping("/{id}/proses")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PermohonanLegalisirDto> prosesPermohonan(
            @Parameter(description = "ID permohonan legalisir") @PathVariable(name = "id") Long permohonanId) {
        PermohonanLegalisirDto permohonan = legalisirService.prosesPermohonan(permohonanId);
        return ResponseEntity.ok(permohonan);
    }

    @Operation(summary = "(Petugas/Admin) Selesaikan Permohonan",
            description = "Mengubah status permohonan menjadi 'SELESAI'. Wajib input nomor resi jika metode pengambilan via POS.")
    @ApiResponses(value = { /* Mirip dengan /verifikasi, tambah error 400 jika resi kosong */ })
    @PutMapping("/{id}/selesai")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PermohonanLegalisirDto> selesaikanPermohonan(
            @Parameter(description = "ID permohonan legalisir") @PathVariable(name = "id") Long permohonanId,
            @RequestBody LegalisirSelesaiDto selesaiDto) {
        PermohonanLegalisirDto permohonan = legalisirService.selesaikanPermohonan(permohonanId, selesaiDto);
        return ResponseEntity.ok(permohonan);
    }
}