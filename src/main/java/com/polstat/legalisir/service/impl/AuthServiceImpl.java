package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.config.JwtTokenProvider;
import com.polstat.legalisir.dto.JwtAuthResponse;
import com.polstat.legalisir.dto.LoginDto;
import com.polstat.legalisir.dto.RegisterDto;
import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.model.Enums;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.repository.UserRepository;
import com.polstat.legalisir.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final ModelMapper modelMapper;


    @Override
    public JwtAuthResponse login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getEmail(),
                        loginDto.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan"));

        String token = jwtTokenProvider.generateToken(user);

        UserDto userDto = modelMapper.map(user, UserDto.class);

        return JwtAuthResponse.builder()
                .accessToken(token)
                .user(userDto)
                .build();
    }

}