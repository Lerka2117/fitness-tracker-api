package com.fitness.service;

import com.fitness.dto.auth.UserCredentialsDto;
import com.fitness.dto.auth.UserRegistrationDto;
import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.dto.auth.RefreshTokenDto;
import org.springframework.security.core.AuthenticationException;

public interface AuthService {

    JwtAuthenticationDto userRegistration(UserRegistrationDto registrationDTO);

    JwtAuthenticationDto singIn(UserCredentialsDto userCredentialsDto) throws AuthenticationException;

    AccessTokenDto refreshToken(RefreshTokenDto refreshTokenDto);

    void logout(String token);

}
