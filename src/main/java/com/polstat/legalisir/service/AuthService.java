package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.JwtAuthResponse;
import com.polstat.legalisir.dto.LoginDto;
import com.polstat.legalisir.dto.RegisterDto;

public interface AuthService {
    JwtAuthResponse login(LoginDto loginDto);
}