package com.healthcare.userservice.service;

import com.healthcare.userservice.dto.AuthenticationRequestDto;
import com.healthcare.userservice.dto.JwtResponseDto;

public interface AuthenticationService {

    JwtResponseDto authenticate(AuthenticationRequestDto requestDto);

}
