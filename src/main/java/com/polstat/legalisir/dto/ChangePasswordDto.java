package com.polstat.legalisir.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordDto {

    @NotEmpty(message = "Password lama tidak boleh kosong")
    private String oldPassword;

    @NotEmpty(message = "Password baru tidak boleh kosong")
    @Size(min = 6, message = "Password baru minimal 6 karakter")
    private String newPassword;
}