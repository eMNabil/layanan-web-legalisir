package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.ChangePasswordDto;
import com.polstat.legalisir.dto.UpdateProfileDto;
import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.model.User;

public interface ProfileService {
    UserDto getMyProfile(User currentUser);
    UserDto updateMyProfile(User currentUser, UpdateProfileDto updateDto);
    void changeMyPassword(User currentUser, ChangePasswordDto changeDto);
}