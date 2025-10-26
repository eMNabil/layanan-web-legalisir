package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.service.UserService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "9. Manajemen Pengguna (Admin)", description = "Endpoint khusus Admin untuk mengelola akun user lain. Pembuatan akun Alumni juga dilakukan di sini oleh Admin/Petugas.")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(summary = "(Admin) Lihat Semua User", description = "Mengambil daftar semua akun pengguna yang terdaftar di sistem.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Daftar user berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto[].class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Hanya Admin)", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @Operation(summary = "(Admin) Lihat Detail User", description = "Mengambil data detail akun pengguna berdasarkan ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data user berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Hanya Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User tidak ditemukan", content = @Content)
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> getUserById(
            @Parameter(description = "ID user yang ingin dilihat") @PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Membuat Akun Baru (Admin/Petugas)",
            description = "ADMIN bisa membuat role apa saja. PETUGAS hanya bisa membuat role ALUMNI.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Akun berhasil dibuat",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Token tidak valid)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Misal: Petugas mencoba membuat Admin, atau Alumni mencoba akses)", content = @Content)
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto, Authentication authentication) {
        User creator = (User) authentication.getPrincipal();
        UserDto createdUser = userService.createUser(userDto, creator);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @Operation(summary = "(Admin) Ubah Data User", description = "Mengupdate data akun pengguna yang sudah ada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User berhasil diupdate",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Data tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Hanya Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> updateUser(
            @Parameter(description = "ID user yang ingin diubah") @PathVariable(name = "id") Long id,
            @Valid @RequestBody UserDto userDto) {
        return ResponseEntity.ok(userService.updateUser(id, userDto));
    }

    @Operation(summary = "(Admin) Hapus User", description = "Menghapus akun pengguna dari sistem (hard delete).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User berhasil dihapus",
                    content = @Content(schema = @Schema(type = "string", example = "User berhasil dihapus."))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Hanya Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User tidak ditemukan", content = @Content)
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(
            @Parameter(description = "ID user yang ingin dinonaktifkan") @PathVariable(name = "id") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User berhasil dinonaktifkan.");
    }
}