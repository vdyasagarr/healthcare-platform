package com.healthcare.userservice.service.impl;

import com.healthcare.userservice.dto.UserDto;
import com.healthcare.userservice.dto.CreateUserRequestDto;
import com.healthcare.userservice.entity.User;
import com.healthcare.userservice.entity.UserRole;
import com.healthcare.userservice.exception.DuplicateResourceException;
import com.healthcare.userservice.exception.ResourceNotFoundException;
import com.healthcare.userservice.logging.CorrelationIdHolder;
import com.healthcare.userservice.repository.UserRepository;
import com.healthcare.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto createUser(CreateUserRequestDto requestDto) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Creating new user with email: {} [correlationId: {}]", requestDto.getEmail(), correlationId);

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            log.warn("Duplicate email registration attempt: {} [correlationId: {}]", requestDto.getEmail(), correlationId);
            throw new DuplicateResourceException("Email already registered: " + requestDto.getEmail());
        }

        long startTime = System.currentTimeMillis();
        User user = User.builder()
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .phone(requestDto.getPhone())
                .role(UserRole.PATIENT)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        long duration = System.currentTimeMillis() - startTime;
        log.info("User created successfully: userId={}, email={}, duration={}ms [correlationId: {}]",
            savedUser.getId(), savedUser.getEmail(), duration, correlationId);
        return mapToDto(savedUser);
    }

    @Override
    public UserDto getUserById(Long id) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching user by id: {} [correlationId: {}]", id, correlationId);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("User not found with id: {} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
        return mapToDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByEmail(String email) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching user by email: {} [correlationId: {}]", email, correlationId);
        return userRepository.findByEmail(email).map(this::mapToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching all users [correlationId: {}]", correlationId);
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto updateUser(Long id, CreateUserRequestDto requestDto) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Updating user: id={}, email={} [correlationId: {}]", id, requestDto.getEmail(), correlationId);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("User not found for update: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });

        if (!user.getEmail().equals(requestDto.getEmail()) &&
            userRepository.existsByEmail(requestDto.getEmail())) {
            log.warn("Duplicate email during update: {} [correlationId: {}]", requestDto.getEmail(), correlationId);
            throw new DuplicateResourceException("Email already registered: " + requestDto.getEmail());
        }

        user.setEmail(requestDto.getEmail());
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        user.setFirstName(requestDto.getFirstName());
        user.setLastName(requestDto.getLastName());
        user.setPhone(requestDto.getPhone());

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: userId={}, email={} [correlationId: {}]",
            updatedUser.getId(), updatedUser.getEmail(), correlationId);
        return mapToDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Deleting user: id={} [correlationId: {}]", id, correlationId);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("User not found for deletion: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });

        userRepository.delete(user);
        log.info("User deleted successfully: id={} [correlationId: {}]", id, correlationId);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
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
    }

}
