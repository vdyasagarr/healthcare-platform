package com.healthcare.userservice.controller;

import com.healthcare.userservice.dto.AuthenticationRequestDto;
import com.healthcare.userservice.dto.JwtResponseDto;
import com.healthcare.userservice.security.JwtTokenProvider;
import com.healthcare.userservice.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> login(@Valid @RequestBody AuthenticationRequestDto requestDto) {
        log.info("Login attempt for email: {}", requestDto.getEmail());
        JwtResponseDto response = authenticationService.authenticate(requestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.ok(false);
        }

        String jwt = token.substring(7);
        boolean isValid = jwtTokenProvider.validateToken(jwt);
        log.info("Token validation result: {}", isValid);
        return ResponseEntity.ok(isValid);
    }

}
