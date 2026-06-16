package com.healthcare.userservice.service;

import com.healthcare.userservice.dto.UserDto;
import com.healthcare.userservice.dto.CreateUserRequestDto;

import java.util.List;
import java.util.Optional;

public interface UserService {

    UserDto createUser(CreateUserRequestDto requestDto);

    UserDto getUserById(Long id);

    Optional<UserDto> getUserByEmail(String email);

    List<UserDto> getAllUsers();

    UserDto updateUser(Long id, CreateUserRequestDto requestDto);

    void deleteUser(Long id);

}
