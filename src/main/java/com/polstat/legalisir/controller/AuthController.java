package com.polstat.legalisir.controller;

import com.polstat.legalisir.dto.JwtAuthResponse;
import com.polstat.legalisir.dto.LoginDto;
import com.polstat.legalisir.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "1. Autentikasi", description = "Endpoint untuk login pengguna.")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login Pengguna", description = "User login untuk mendapatkan access token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login berhasil, token JWT diberikan",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = JwtAuthResponse.class)) }),
            @ApiResponse(responseCode = "401", description = "Kredensial tidak valid (Email atau password salah / Akun dinonaktifkan)",
                    content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<JwtAuthResponse> login(@Valid @RequestBody LoginDto loginDto) {
        JwtAuthResponse jwtAuthResponse = authService.login(loginDto);
        return new ResponseEntity<>(jwtAuthResponse, HttpStatus.OK);
    }
}