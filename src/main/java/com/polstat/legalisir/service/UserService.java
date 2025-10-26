package com.polstat.legalisir.service;

import com.polstat.legalisir.dto.UserDto;
import com.polstat.legalisir.model.User;
import java.util.List;

public interface UserService {
    List<UserDto> getAllUsers();
    UserDto createUser(UserDto userDto, User creator);
    UserDto updateUser(Long id, UserDto userDto);
    void deleteUser(Long id);
    UserDto getUserById(Long id);
}