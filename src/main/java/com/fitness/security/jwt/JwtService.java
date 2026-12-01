package com.fitness.security.jwt;

import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.entity.RefreshToken;
import com.fitness.entity.User;
import com.fitness.exception.TokenRefreshException;
import com.fitness.repository.RefreshTokenRepository;
import com.fitness.security.RefreshTokenEncoder;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.fitness.config.JwtProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtService {
    private final JwtProperties properties;





    private final RefreshTokenRepository refreshTokenRepository;

    private final RefreshTokenEncoder refreshTokenEncoder;

    private static final Logger LOGGER = LogManager.getLogger(JwtService.class);

    @Data
    @AllArgsConstructor
    public static class TokenPair {
        private String accessToken;
        private String refreshToken;
        private RefreshToken refreshTokenEntity;
    }

    public JwtAuthenticationDto generateAuthToken(User user) {
        TokenPair tokenPair = generateTokenPair(user);

        JwtAuthenticationDto jwtDto = new JwtAuthenticationDto();
        jwtDto.setToken(tokenPair.getAccessToken());
        jwtDto.setRefreshToken(tokenPair.getRefreshToken()); // сырой токен для клиента

        return jwtDto;
    }

    public TokenPair generateTokenPair(User user) {

        String accessToken = generateJwtToken(user);


        String rawToken = UUID.randomUUID().toString();
        String tokenHash = refreshTokenEncoder.encodeToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setExpiresAt(Instant.now().plusMillis(properties.getRefreshExpiration()));
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return new TokenPair(accessToken, rawToken, refreshToken);
    }

    public AccessTokenDto refreshAccessToken(String rawRefreshToken) {
        String tokenHash = refreshTokenEncoder.encodeToken(rawRefreshToken);

        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new TokenRefreshException(
                        "Refresh token not found",
                        HttpStatus.UNAUTHORIZED
                ));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new TokenRefreshException(
                    "Refresh token expired. Please login again.",
                    HttpStatus.UNAUTHORIZED
            );
        }

        if (refreshToken.isRevoked()) {
            throw new TokenRefreshException(
                    "Refresh token revoked",
                    HttpStatus.UNAUTHORIZED
            );
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        TokenPair newTokenPair = generateTokenPair(refreshToken.getUser());

        AccessTokenDto accessDto = new AccessTokenDto();
        accessDto.setAccessToken(newTokenPair.getAccessToken());

        return accessDto;
    }

    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    public boolean validateJwtToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException expEx) {
            LOGGER.error("Expired JwtException", expEx);
        } catch (UnsupportedJwtException expEx) {
            LOGGER.error("Unsupported JwtException", expEx);
        } catch (MalformedJwtException expEX) {
            LOGGER.error("Malformed JwtException", expEX);
        } catch (SecurityException expEx) {
            LOGGER.error("Security exception", expEx);
        } catch (Exception expEx) {
            LOGGER.error("invalid token", expEx);
        }
        return false;
    }

    private String generateJwtToken(User user) {
        return Jwts.builder()
                .subject(user.getUserCredentials().getEmail())
                .expiration(new Date(System.currentTimeMillis() + properties.getExpiration()))
                .signWith(getSignInKey())
                .compact();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(properties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
