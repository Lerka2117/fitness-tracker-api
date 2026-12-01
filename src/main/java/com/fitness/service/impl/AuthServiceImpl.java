package com.fitness.service.impl;

import com.fitness.dto.auth.UserCredentialsDto;
import com.fitness.dto.auth.UserRegistrationDto;
import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.dto.auth.RefreshTokenDto;
import com.fitness.entity.User;
import com.fitness.entity.UserCredentials;
import com.fitness.exception.TokenRefreshException;
import com.fitness.exception.UserAlreadyExistsException;
import com.fitness.repository.RefreshTokenRepository;
import com.fitness.repository.UserRepository;
import com.fitness.security.jwt.JwtService;
import com.fitness.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public JwtAuthenticationDto userRegistration(UserRegistrationDto registrationDTO) {

        if (userRepository.findByEmailIgnoreCase(registrationDTO.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User with email " + registrationDTO.getEmail()
                    + " already exists");
        }

        String hashedPassword = passwordEncoder.encode(registrationDTO.getPassword());

        UserCredentials userCredentials = UserCredentials.builder()
                .email(registrationDTO.getEmail())
                .passwordHash(hashedPassword)
                .build();

        User user = User.builder()
                .username(registrationDTO.getUsername())
                .userCredentials(userCredentials)
                .build();

        userCredentials.setUser(user);

        userRepository.save(user);

        return jwtService.generateAuthToken(user);
    }

    @Override
    public JwtAuthenticationDto singIn(UserCredentialsDto userCredentialsDto) throws AuthenticationException {

        User user = findByCredentials(userCredentialsDto);

        return jwtService.generateAuthToken(user);
    }

    @Override
    public AccessTokenDto refreshToken(RefreshTokenDto refreshTokenDto) {

        String refreshToken = refreshTokenDto.getRefreshToken();

        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new TokenRefreshException(
                    "Refresh token is required",
                    HttpStatus.BAD_REQUEST
            );
        }

        return jwtService.refreshAccessToken(refreshToken);
    }

    @Override
    public void logout(String token) {

        String email = jwtService.getEmailFromToken(token);

        Optional<User> user = userRepository.findByEmailIgnoreCase(email);

        user.ifPresent(value -> refreshTokenRepository.revokeAllUserTokens(value.getId()));
    }

    private User findByCredentials(UserCredentialsDto userCredentialsDto) throws AuthenticationException {
        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(userCredentialsDto.getEmail());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (passwordEncoder.matches(userCredentialsDto.getPassword(), user.getUserCredentials().getPasswordHash())) {
                return user;
            }
        }
        throw new BadCredentialsException("Email or password is not correct");
    }

    private User findByEmail(String email) throws Exception {
        return userRepository.findByEmailIgnoreCase(email).orElseThrow(() ->
                new Exception(String.format("User with email %s not found", email)));
    }
}