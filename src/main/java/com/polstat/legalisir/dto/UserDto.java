package com.polstat.legalisir.dto;

import com.polstat.legalisir.model.Enums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String nama;
    private String email;
    private Enums.Role role;
    private String password;
}