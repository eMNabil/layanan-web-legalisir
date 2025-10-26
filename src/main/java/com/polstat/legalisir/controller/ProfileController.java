package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.ChangePasswordDto;
import com.polstat.legalisir.dto.UpdateProfileDto;
import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "2. Profil Pengguna", description = "Endpoint untuk pengguna mengelola akun mereka sendiri.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()")
public class ProfileController {

    private final ProfileService profileService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    @Operation(summary = "Lihat Profil Sendiri", description = "Mengambil data profil pengguna yang sedang login.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil berhasil diambil",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)) }),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Token tidak valid)", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMyProfile() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(profileService.getMyProfile(currentUser));
    }

    @Operation(summary = "Edit Profil Sendiri", description = "Mengupdate nama pengguna yang sedang login.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil berhasil diupdate",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)) }),
            @ApiResponse(responseCode = "400", description = "Bad Request (Nama kosong)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMyProfile(@Valid @RequestBody UpdateProfileDto updateDto) {
        User currentUser = getCurrentUser();
        UserDto updatedUser = profileService.updateMyProfile(currentUser, updateDto);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Ganti Password Sendiri", description = "Mengganti password pengguna yang sedang login.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password berhasil diubah"),
            @ApiResponse(responseCode = "400", description = "Bad Request (Password lama salah / Password baru tidak valid)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PutMapping("/password")
    public ResponseEntity<String> changeMyPassword(@Valid @RequestBody ChangePasswordDto changeDto) {
        User currentUser = getCurrentUser();
        profileService.changeMyPassword(currentUser, changeDto);
        return ResponseEntity.ok("Password berhasil diubah.");
    }


}