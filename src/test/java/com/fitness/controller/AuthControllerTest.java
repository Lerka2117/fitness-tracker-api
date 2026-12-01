package com.fitness.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.dto.auth.RefreshTokenDto;
import com.fitness.dto.auth.UserCredentialsDto;
import com.fitness.dto.auth.UserRegistrationDto;
import com.fitness.service.AuthService;
import com.fitness.security.jwt.JwtService;
import com.fitness.security.CustomUserServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private AuthService authService;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private JwtService jwtService;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private CustomUserServiceImpl customUserService;

    @Test
    void registerUser_ShouldReturnCreatedWithJwtTokens() throws Exception {
        UserRegistrationDto request = new UserRegistrationDto();
        request.setUsername("john_doe");
        request.setEmail("john.doe@example.com");
        request.setPassword("securePassword123");

        JwtAuthenticationDto response = new JwtAuthenticationDto();
        response.setToken("access-token");
        response.setRefreshToken("refresh-token");

        when(authService.userRegistration(any(UserRegistrationDto.class))).thenReturn(response);

        mockMvc.perform(post("/registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService).userRegistration(Mockito.any(UserRegistrationDto.class));
    }

    @Test
    void registerUser_ShouldReturnBadRequestWhenDataInvalid() throws Exception {
        UserRegistrationDto request = new UserRegistrationDto();
        request.setUsername(""); // невалидное значение
        request.setEmail("not-an-email");
        request.setPassword("123"); // короче 6 символов

        mockMvc.perform(post("/registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).userRegistration(any(UserRegistrationDto.class));
    }

    @Test
    void singIn_ShouldReturnOkWithJwtTokens() throws Exception {
        UserCredentialsDto request = new UserCredentialsDto();
        request.setEmail("john.doe@example.com");
        request.setPassword("securePassword123");

        JwtAuthenticationDto response = new JwtAuthenticationDto();
        response.setToken("access-token");
        response.setRefreshToken("refresh-token");

        when(authService.singIn(any(UserCredentialsDto.class))).thenReturn(response);

        mockMvc.perform(post("/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService).singIn(Mockito.any(UserCredentialsDto.class));
    }

    @Test
    void singIn_ShouldReturnBadRequestWhenCredentialsInvalid() throws Exception {
        UserCredentialsDto request = new UserCredentialsDto();
        request.setEmail("invalid-email");
        request.setPassword(""); // пустой пароль

        mockMvc.perform(post("/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).singIn(any(UserCredentialsDto.class));
    }

    @Test
    void refresh_ShouldReturnOkWithNewAccessToken() throws Exception {
        RefreshTokenDto request = new RefreshTokenDto();
        request.setRefreshToken("refresh-token");

        AccessTokenDto response = new AccessTokenDto();
        response.setAccessToken("new-access-token");

        when(authService.refreshToken(any(RefreshTokenDto.class))).thenReturn(response);

        mockMvc.perform(post("/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accessToken").value("new-access-token"));

        verify(authService).refreshToken(Mockito.any(RefreshTokenDto.class));
    }

    @Test
    void refresh_ShouldReturnBadRequestWhenRefreshTokenMissing() throws Exception {
        // пустое тело запроса, поле refreshToken отсутствует
        mockMvc.perform(post("/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(authService, never()).refreshToken(any(RefreshTokenDto.class));
    }

    @Test
    void logout_ShouldReturnNoContentAndCallServiceWithTokenWithoutBearerPrefix() throws Exception {
        String bearerToken = "Bearer some-jwt-token";

        mockMvc.perform(post("/logout")
                        .header("Authorization", bearerToken))
                .andExpect(status().isNoContent());

        verify(authService).logout("some-jwt-token");
    }

}

