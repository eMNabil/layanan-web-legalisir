package com.polstat.legalisir.service.impl;

import com.polstat.legalisir.dto.ChangePasswordDto;
import com.polstat.legalisir.dto.UpdateProfileDto;
import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.exception.LegalisirException;
import com.polstat.legalisir.exception.ResourceNotFoundException;
import com.polstat.legalisir.model.User;
import com.polstat.legalisir.repository.UserRepository;
import com.polstat.legalisir.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    private User getUserFromPrincipal(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));
    }

    @Override
    public UserDto getMyProfile(User currentUser) {
        User user = getUserFromPrincipal(currentUser);
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto updateMyProfile(User currentUser, UpdateProfileDto updateDto) {
        User user = getUserFromPrincipal(currentUser);

        user.setNama(updateDto.getNama());

        User updatedUser = userRepository.save(user);
        return modelMapper.map(updatedUser, UserDto.class);
    }

    @Override
    @Transactional
    public void changeMyPassword(User currentUser, ChangePasswordDto changeDto) {
        User user = getUserFromPrincipal(currentUser);

        if (!passwordEncoder.matches(changeDto.getOldPassword(), user.getPassword())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Password lama salah");
        }

        if (passwordEncoder.matches(changeDto.getNewPassword(), user.getPassword())) {
            throw new LegalisirException(HttpStatus.BAD_REQUEST, "Password baru tidak boleh sama dengan password lama");
        }

        user.setPassword(passwordEncoder.encode(changeDto.getNewPassword()));
        userRepository.save(user);
    }


}