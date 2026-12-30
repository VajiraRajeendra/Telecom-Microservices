
package com.telecom.auth_service.service.impl;

import com.telecom.auth_service.dto.UserRegistrationRequestDto;
import com.telecom.auth_service.dto.UserResponseDto;
import com.telecom.auth_service.entity.User;
import com.telecom.auth_service.repository.UserRepository;
import com.telecom.auth_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponseDto registerUser(UserRegistrationRequestDto request) {

        // 1. Check whether username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // 2. Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // 3. Create User entity
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .accountNonLocked(true)
                .build();

        // 4. Save user in database
        User savedUser = userRepository.save(user);

        // 5. Convert saved User entity into response DTO
        Set<String> roleNames = savedUser.getRoles()
                .stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        return UserResponseDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .enabled(savedUser.isEnabled())
                .roles(roleNames)
                .createdAt(savedUser.getCreatedAt())
                .build();
    }
}
