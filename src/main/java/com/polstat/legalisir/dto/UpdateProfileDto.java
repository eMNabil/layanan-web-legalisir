package com.polstat.legalisir.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UpdateProfileDto {
    @NotEmpty(message = "Nama tidak boleh kosong")
    private String nama;
}