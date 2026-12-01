package com.fitness.security.jwt;

import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.entity.RefreshToken;
import com.fitness.entity.User;
import com.fitness.entity.UserCredentials;
import com.fitness.exception.TokenRefreshException;
import com.fitness.repository.RefreshTokenRepository;
import com.fitness.security.RefreshTokenEncoder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private RefreshTokenEncoder refreshTokenEncoder;

    @InjectMocks
    private JwtService jwtService;

    private String rawSecret;

    @BeforeEach
    void setup() {
        // Генерируем секрет достаточной длины (>= 256 бит) и кодируем в Base64
        rawSecret = Base64.getEncoder().encodeToString("test-secret-key-test-secret-key-32bytes!!".getBytes());
        com.fitness.config.JwtProperties properties = new com.fitness.config.JwtProperties();
        properties.setSecret(rawSecret);
        properties.setExpiration(3600000L);
        properties.setRefreshExpiration(7200000L);
        ReflectionTestUtils.setField(jwtService, "properties", properties);
    }

    private User createUser() {
        UserCredentials credentials = UserCredentials.builder()
                .email("john.doe@example.com")
                .passwordHash("hash")
                .build();
        User user = User.builder()
                .id(1L)
                .username("john_doe")
                .userCredentials(credentials)
                .build();
        credentials.setUser(user);
        return user;
    }

    @Test
    void generateAuthToken_ShouldReturnJwtAuthenticationDto() {
        User user = createUser();

        when(refreshTokenEncoder.encodeToken(anyString())).thenReturn("encoded-refresh");

        JwtAuthenticationDto result = jwtService.generateAuthToken(user);

        assertThat(result.getToken()).isNotBlank();
        assertThat(result.getRefreshToken()).isNotBlank();
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void generateAuthToken_ShouldPropagateEncoderException() {
        User user = createUser();

        when(refreshTokenEncoder.encodeToken(anyString()))
                .thenThrow(new RuntimeException("Encode error"));

        assertThatThrownBy(() -> jwtService.generateAuthToken(user))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void refreshAccessToken_ShouldReturnNewAccessToken() {
        String rawRefresh = UUID.randomUUID().toString();
        String encoded = "encoded";

        when(refreshTokenEncoder.encodeToken(rawRefresh)).thenReturn(encoded);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(1L);
        refreshToken.setTokenHash(encoded);
        refreshToken.setUser(createUser());
        refreshToken.setExpiresAt(Instant.now().plusSeconds(3600));
        refreshToken.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(encoded)).thenReturn(Optional.of(refreshToken));

        AccessTokenDto accessTokenDto = jwtService.refreshAccessToken(rawRefresh);

        assertThat(accessTokenDto.getAccessToken()).isNotBlank();

        // Проверяем, что старый refresh токен помечается как отозванный и сохраняется
        assertThat(refreshToken.isRevoked()).isTrue();
        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void refreshAccessToken_ShouldThrowWhenTokenNotFound() {
        when(refreshTokenEncoder.encodeToken("raw")).thenReturn("encoded");
        when(refreshTokenRepository.findByTokenHash("encoded")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jwtService.refreshAccessToken("raw"))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void getEmailFromToken_ShouldReturnEmail() {
        // Собираем JWT токен тем же секретом, который использует сервис
        SecretKey key = (SecretKey) ReflectionTestUtils.invokeMethod(jwtService, "getSignInKey");

        String token = Jwts.builder()
                .subject("john.doe@example.com")
                .expiration(new Date(System.currentTimeMillis() + 3600000L))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        String email = jwtService.getEmailFromToken(token);

        assertThat(email).isEqualTo("john.doe@example.com");
    }

    @Test
    void getEmailFromToken_ShouldThrowForInvalidToken() {
        assertThatThrownBy(() -> jwtService.getEmailFromToken("invalid-token"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void validateJwtToken_ShouldReturnTrueForValidToken() {
        SecretKey key = (SecretKey) ReflectionTestUtils.invokeMethod(jwtService, "getSignInKey");

        String token = Jwts.builder()
                .subject("john.doe@example.com")
                .expiration(new Date(System.currentTimeMillis() + 3600000L))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        boolean valid = jwtService.validateJwtToken(token);

        assertThat(valid).isTrue();
    }

    @Test
    void validateJwtToken_ShouldReturnFalseForInvalidToken() {
        boolean valid = jwtService.validateJwtToken("invalid-token");

        assertThat(valid).isFalse();
    }
}

