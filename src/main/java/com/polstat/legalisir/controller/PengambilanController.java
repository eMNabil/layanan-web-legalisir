package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.CreatePermohonanPengambilanDto;
import com.polstat.legalisir.dto.PengambilanSelesaiDto;
import com.polstat.legalisir.dto.PermohonanPengambilanDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.service.PengambilanService;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pengambilan")
@RequiredArgsConstructor
@Tag(name = "4. Pengambilan Dokumen Asli", description = "Alur proses pengajuan dan pemrosesan pengambilan dokumen asli.")
@SecurityRequirement(name = "bearerAuth")
public class PengambilanController {

    private final PengambilanService pengambilanService;

    @Operation(summary = "Alumni Mengajukan Pengambilan Baru",
            description = "Membuat permohonan pengambilan dokumen asli baru. Sistem akan otomatis memvalidasi kepemilikan dokumen.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Permohonan berhasil dibuat",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanPengambilanDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Misal: Alamat kosong saat memilih POS)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Role bukan ALUMNI)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Data Ijazah/Transkrip milik user tidak ditemukan", content = @Content)
    })
    @PostMapping
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<PermohonanPengambilanDto> createPermohonan(
                                                                      @Valid @RequestBody CreatePermohonanPengambilanDto createDto) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        PermohonanPengambilanDto permohonan = pengambilanService.createPermohonanPengambilan(user, createDto);
        return new ResponseEntity<>(permohonan, HttpStatus.CREATED);
    }

    @Operation(summary = "Alumni Melihat Status Permohonan Pengambilannya",
            description = "Mengambil daftar semua permohonan pengambilan dokumen asli milik user dengan ID tertentu. Alumni hanya bisa akses ID miliknya.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar permohonan berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanPengambilanDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Alumni mencoba akses ID lain)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User tidak ditemukan", content = @Content)
    })
    @GetMapping("/user/{id}")
    @PreAuthorize("hasAnyRole('ALUMNI', 'PETUGAS', 'ADMIN')")
    public ResponseEntity<List<PermohonanPengambilanDto>> getPermohonanByUser(
                                                                               @Parameter(description = "ID user alumni") @PathVariable(name = "id") Long userId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        if (currentUser.getRole() == Enums.Role.ALUMNI && !currentUser.getId().equals(userId)) {
            throw new LegalisirException(HttpStatus.FORBIDDEN, "Anda tidak memiliki akses ke data ini.");
        }

        List<PermohonanPengambilanDto> permohonans = pengambilanService.getPermohonanPengambilanByUserId(userId);
        return ResponseEntity.ok(permohonans);
    }

    @Operation(summary = "(Petugas/Admin) Melihat Semua Permohonan Pengambilan",
            description = "Mengambil daftar semua permohonan pengambilan dokumen asli yang ada di sistem.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar permohonan berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanPengambilanDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Role tidak diizinkan)", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<List<PermohonanPengambilanDto>> getAllPermohonan() {
        return ResponseEntity.ok(pengambilanService.getAllPermohonanPengambilan());
    }

    @Operation(summary = "(Petugas/Admin) Verifikasi Permohonan Pengambilan",
            description = "Mengubah status permohonan pengambilan menjadi 'DIVERIFIKASI'.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status berhasil diubah",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanPengambilanDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Status awal bukan DIAJUKAN)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Permohonan tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}/verifikasi")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PermohonanPengambilanDto> verifikasiPermohonan(
                                                                          @Parameter(description = "ID permohonan pengambilan") @PathVariable(name = "id") Long permohonanId) {
        PermohonanPengambilanDto permohonan = pengambilanService.verifikasiPermohonanPengambilan(permohonanId);
        return ResponseEntity.ok(permohonan);
    }

    @Operation(summary = "(Petugas/Admin) Selesaikan Permohonan Pengambilan",
            description = "Mengubah status permohonan pengambilan menjadi 'SELESAI'. Wajib input nomor resi jika metode pengambilan via POS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status berhasil diubah",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PermohonanPengambilanDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Status awal bukan DIVERIFIKASI / Resi kosong untuk POS)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Permohonan tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}/selesai")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PermohonanPengambilanDto> selesaikanPermohonan(
                                                                          @Parameter(description = "ID permohonan pengambilan") @PathVariable(name = "id") Long permohonanId,
                                                                          @RequestBody PengambilanSelesaiDto selesaiDto) {

        PermohonanPengambilanDto permohonan = pengambilanService.selesaikanPermohonanPengambilan(permohonanId, selesaiDto);
        return ResponseEntity.ok(permohonan);
    }
}