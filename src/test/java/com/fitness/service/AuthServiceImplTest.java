package com.fitness.service;

import com.fitness.dto.auth.*;
import com.fitness.entity.User;
import com.fitness.entity.UserCredentials;
import com.fitness.exception.TokenRefreshException;
import com.fitness.exception.UserAlreadyExistsException;
import com.fitness.repository.RefreshTokenRepository;
import com.fitness.repository.UserRepository;
import com.fitness.security.jwt.JwtService;
import com.fitness.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void userRegistration_ShouldCreateUserAndReturnTokens() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("john_doe");
        dto.setEmail("john.doe@example.com");
        dto.setPassword("password");

        when(userRepository.findByEmailIgnoreCase(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("hashed");

        UserCredentials credentials = UserCredentials.builder()
                .email(dto.getEmail())
                .passwordHash("hashed")
                .build();
        User user = User.builder()
                .id(1L)
                .username(dto.getUsername())
                .userCredentials(credentials)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(user);

        JwtAuthenticationDto jwtDto = new JwtAuthenticationDto();
        jwtDto.setToken("access");
        jwtDto.setRefreshToken("refresh");
        when(jwtService.generateAuthToken(any(User.class))).thenReturn(jwtDto);

        JwtAuthenticationDto result = authService.userRegistration(dto);

        assertThat(result.getToken()).isEqualTo("access");
        assertThat(result.getRefreshToken()).isEqualTo("refresh");
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateAuthToken(any(User.class));
    }

    @Test
    void userRegistration_ShouldThrowWhenEmailExists() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setEmail("john.doe@example.com");

        when(userRepository.findByEmailIgnoreCase(dto.getEmail()))
                .thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> authService.userRegistration(dto))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void singIn_ShouldReturnTokensForValidCredentials() {
        UserCredentialsDto dto = new UserCredentialsDto();
        dto.setEmail("john.doe@example.com");
        dto.setPassword("password");

        UserCredentials credentials = UserCredentials.builder()
                .email(dto.getEmail())
                .passwordHash("hashed")
                .build();
        User user = User.builder()
                .id(1L)
                .username("john_doe")
                .userCredentials(credentials)
                .build();

        when(userRepository.findByEmailIgnoreCase(dto.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(dto.getPassword(), "hashed")).thenReturn(true);

        JwtAuthenticationDto jwtDto = new JwtAuthenticationDto();
        jwtDto.setToken("access");
        jwtDto.setRefreshToken("refresh");
        when(jwtService.generateAuthToken(user)).thenReturn(jwtDto);

        JwtAuthenticationDto result = authService.singIn(dto);

        assertThat(result.getToken()).isEqualTo("access");
        verify(jwtService).generateAuthToken(user);
    }

    @Test
    void singIn_ShouldThrowWhenCredentialsInvalid() {
        UserCredentialsDto dto = new UserCredentialsDto();
        dto.setEmail("john.doe@example.com");
        dto.setPassword("wrong");

        when(userRepository.findByEmailIgnoreCase(dto.getEmail()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.singIn(dto))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void refreshToken_ShouldDelegateToJwtService() {
        RefreshTokenDto dto = new RefreshTokenDto();
        dto.setRefreshToken("raw-refresh");

        AccessTokenDto accessTokenDto = new AccessTokenDto();
        accessTokenDto.setAccessToken("new-access");
        when(jwtService.refreshAccessToken("raw-refresh")).thenReturn(accessTokenDto);

        AccessTokenDto result = authService.refreshToken(dto);

        assertThat(result.getAccessToken()).isEqualTo("new-access");
        verify(jwtService).refreshAccessToken("raw-refresh");
    }

    @Test
    void refreshToken_ShouldThrowWhenTokenEmpty() {
        RefreshTokenDto dto = new RefreshTokenDto();
        dto.setRefreshToken("  ");

        assertThatThrownBy(() -> authService.refreshToken(dto))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void logout_ShouldRevokeAllTokensForUser() {
        String token = "jwt-token";
        String email = "john.doe@example.com";

        when(jwtService.getEmailFromToken(token)).thenReturn(email);

        User user = User.builder()
                .id(1L)
                .username("john_doe")
                .userCredentials(UserCredentials.builder().email(email).passwordHash("hash").build())
                .build();

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));

        authService.logout(token);

        verify(refreshTokenRepository).revokeAllUserTokens(1L);
    }

    @Test
    void logout_ShouldNotRevokeTokensWhenUserNotFound() {
        String token = "jwt-token";
        String email = "john.doe@example.com";

        when(jwtService.getEmailFromToken(token)).thenReturn(email);
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        authService.logout(token);

        verify(refreshTokenRepository, never()).revokeAllUserTokens(anyLong());
    }
}

