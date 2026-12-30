package com.telecom.auth_service.service;

import com.telecom.auth_service.dto.UserRegistrationRequestDto;
import com.telecom.auth_service.dto.UserResponseDto;

public interface UserService {

    UserResponseDto registerUser(UserRegistrationRequestDto request);

}