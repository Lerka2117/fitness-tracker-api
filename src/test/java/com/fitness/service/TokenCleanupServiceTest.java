package com.fitness.service;

import com.fitness.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class TokenCleanupServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private TokenCleanupService tokenCleanupService;

    @Test
    void cleanupExpiredTokens_ShouldDeleteExpiredTokens() {
        tokenCleanupService.cleanupExpiredTokens();

        verify(refreshTokenRepository).deleteAllExpiredSince(any());
    }

    @Test
    void cleanupExpiredTokens_ShouldPropagateRepositoryException() {
        doThrow(new RuntimeException("DB error"))
                .when(refreshTokenRepository).deleteAllExpiredSince(any());

        assertThatThrownBy(() -> tokenCleanupService.cleanupExpiredTokens())
                .isInstanceOf(RuntimeException.class);
    }
}

