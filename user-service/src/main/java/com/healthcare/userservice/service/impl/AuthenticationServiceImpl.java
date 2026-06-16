package com.healthcare.userservice.service.impl;

import com.healthcare.userservice.dto.AuthenticationRequestDto;
import com.healthcare.userservice.dto.JwtResponseDto;
import com.healthcare.userservice.dto.UserDto;
import com.healthcare.userservice.entity.User;
import com.healthcare.userservice.exception.ResourceNotFoundException;
import com.healthcare.userservice.repository.UserRepository;
import com.healthcare.userservice.security.JwtTokenProvider;
import com.healthcare.userservice.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Override
    public JwtResponseDto authenticate(AuthenticationRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + requestDto.getEmail()));

        if (!user.getIsActive()) {
            throw new ResourceNotFoundException("User account is inactive");
        }

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateTokenFromEmail(user.getEmail());
        UserDto userDto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .profilePictureUrl(user.getProfilePictureUrl())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();

        return JwtResponseDto.builder()
                .token(token)
                .type("Bearer")
                .expiresIn(jwtExpiration / 1000)
                .user(userDto)
                .build();
    }

}
