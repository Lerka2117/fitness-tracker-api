package com.fitness.controller;

import com.fitness.dto.common.PageResponseDto;
import com.fitness.dto.media.MediaRequestDto;
import com.fitness.dto.media.MediaResponseDto;
import com.fitness.dto.workout.WorkoutFilterDto;
import com.fitness.dto.workout.WorkoutRequestDto;
import com.fitness.dto.workout.WorkoutResponseDto;
import com.fitness.entity.User;
import com.fitness.entity.UserCredentials;
import com.fitness.entity.WorkoutType;
import com.fitness.security.CustomUserDetails;
import com.fitness.service.WorkoutService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkoutControllerTest {

    @Mock
    private WorkoutService workoutService;

    @InjectMocks
    private WorkoutController workoutController;

    private CustomUserDetails createPrincipal(Long userId) {
        UserCredentials credentials = UserCredentials.builder()
                .email("john.doe@example.com")
                .passwordHash("hash")
                .build();
        User user = User.builder()
                .id(userId)
                .username("john_doe")
                .userCredentials(credentials)
                .build();
        credentials.setUser(user);
        return new CustomUserDetails(user);
    }

    @Test
    void getUserWorkouts_ShouldReturnPageOfWorkouts() {
        CustomUserDetails principal = createPrincipal(1L);
        WorkoutFilterDto filter = new WorkoutFilterDto();

        WorkoutResponseDto workoutResponse = new WorkoutResponseDto();
        workoutResponse.setId(10L);
        workoutResponse.setTitle("Morning Run");
        workoutResponse.setType(WorkoutType.CARDIO);

        PageResponseDto<WorkoutResponseDto> page = PageResponseDto.<WorkoutResponseDto>builder()
                .content(List.of(workoutResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(workoutService.getUserWorkouts(eq(1L), any(WorkoutFilterDto.class))).thenReturn(page);

        ResponseEntity<PageResponseDto<WorkoutResponseDto>> responseEntity =
                workoutController.getUserWorkouts(principal, filter);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody().getContent()).hasSize(1);
        assertThat(responseEntity.getBody().getContent().get(0).getId()).isEqualTo(10L);

        verify(workoutService).getUserWorkouts(eq(1L), any(WorkoutFilterDto.class));
    }

    @Test
    void getUserWorkouts_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(1L);
        WorkoutFilterDto filter = new WorkoutFilterDto();

        when(workoutService.getUserWorkouts(eq(1L), any(WorkoutFilterDto.class)))
                .thenThrow(new RuntimeException("Service error"));

        assertThatThrownBy(() -> workoutController.getUserWorkouts(principal, filter))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void getWorkoutById_ShouldReturnWorkout() {
        CustomUserDetails principal = createPrincipal(2L);

        WorkoutResponseDto workoutResponse = new WorkoutResponseDto();
        workoutResponse.setId(20L);
        workoutResponse.setTitle("Evening Yoga");
        workoutResponse.setType(WorkoutType.STRENGTH);

        when(workoutService.getWorkoutById(2L, 20L)).thenReturn(workoutResponse);

        ResponseEntity<WorkoutResponseDto> responseEntity =
                workoutController.getWorkoutById(principal, 20L);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody().getId()).isEqualTo(20L);
        assertThat(responseEntity.getBody().getTitle()).isEqualTo("Evening Yoga");

        verify(workoutService).getWorkoutById(2L, 20L);
    }

    @Test
    void getWorkoutById_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(2L);

        when(workoutService.getWorkoutById(2L, 20L))
                .thenThrow(new RuntimeException("Not found"));

        assertThatThrownBy(() -> workoutController.getWorkoutById(principal, 20L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void createWorkout_ShouldReturnCreatedWorkout() {
        CustomUserDetails principal = createPrincipal(3L);

        WorkoutRequestDto requestDto = new WorkoutRequestDto();
        requestDto.setTitle("Morning Run");
        requestDto.setType(WorkoutType.CARDIO);
        requestDto.setDate(LocalDate.now().minusDays(1));
        requestDto.setDurationMinutes(30);

        WorkoutResponseDto workoutResponse = new WorkoutResponseDto();
        workoutResponse.setId(30L);
        workoutResponse.setTitle("Morning Run");
        workoutResponse.setType(WorkoutType.CARDIO);

        when(workoutService.createWorkout(3L, requestDto)).thenReturn(workoutResponse);

        ResponseEntity<WorkoutResponseDto> responseEntity =
                workoutController.createWorkout(principal, requestDto);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody().getId()).isEqualTo(30L);

        verify(workoutService).createWorkout(3L, requestDto);
    }

    @Test
    void createWorkout_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(3L);

        WorkoutRequestDto requestDto = new WorkoutRequestDto();
        requestDto.setTitle("Morning Run");
        requestDto.setType(WorkoutType.CARDIO);
        requestDto.setDate(LocalDate.now().minusDays(1));
        requestDto.setDurationMinutes(30);

        when(workoutService.createWorkout(3L, requestDto))
                .thenThrow(new RuntimeException("Validation failed"));

        assertThatThrownBy(() -> workoutController.createWorkout(principal, requestDto))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void updateWorkout_ShouldReturnUpdatedWorkout() {
        CustomUserDetails principal = createPrincipal(4L);

        WorkoutRequestDto requestDto = new WorkoutRequestDto();
        requestDto.setTitle("Updated Run");
        requestDto.setType(WorkoutType.CARDIO);
        requestDto.setDate(LocalDate.now().minusDays(2));
        requestDto.setDurationMinutes(45);

        WorkoutResponseDto workoutResponse = new WorkoutResponseDto();
        workoutResponse.setId(40L);
        workoutResponse.setTitle("Updated Run");
        workoutResponse.setType(WorkoutType.CARDIO);

        when(workoutService.updateWorkout(4L, 40L, requestDto)).thenReturn(workoutResponse);

        ResponseEntity<WorkoutResponseDto> responseEntity =
                workoutController.updateWorkout(principal, 40L, requestDto);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody().getTitle()).isEqualTo("Updated Run");

        verify(workoutService).updateWorkout(4L, 40L, requestDto);
    }

    @Test
    void updateWorkout_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(4L);

        WorkoutRequestDto requestDto = new WorkoutRequestDto();
        requestDto.setTitle("Updated Run");
        requestDto.setType(WorkoutType.CARDIO);
        requestDto.setDate(LocalDate.now().minusDays(2));
        requestDto.setDurationMinutes(45);

        when(workoutService.updateWorkout(4L, 40L, requestDto))
                .thenThrow(new RuntimeException("Not found"));

        assertThatThrownBy(() -> workoutController.updateWorkout(principal, 40L, requestDto))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void deleteWorkout_ShouldReturnNoContent() {
        CustomUserDetails principal = createPrincipal(5L);

        ResponseEntity<Void> responseEntity =
                workoutController.deleteWorkout(principal, 50L);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(workoutService).deleteWorkout(5L, 50L);
    }

    @Test
    void deleteWorkout_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(5L);

        doThrow(new RuntimeException("Not found"))
                .when(workoutService).deleteWorkout(5L, 50L);

        assertThatThrownBy(() -> workoutController.deleteWorkout(principal, 50L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void uploadMedia_ShouldReturnCreatedMediaResponse() {
        CustomUserDetails principal = createPrincipal(6L);

        MockMultipartFile file = new MockMultipartFile(
                "file", "progress.jpg", "image/jpeg", "dummy".getBytes());

        MediaRequestDto requestDto = new MediaRequestDto();
        requestDto.setWorkoutId(60L);
        requestDto.setFile(file);

        MediaResponseDto mediaResponse = MediaResponseDto.builder()
                .id(100L)
                .fileName("progress.jpg")
                .fileType("image/jpeg")
                .workoutId(60L)
                .build();

        when(workoutService.uploadMedia(6L, requestDto)).thenReturn(mediaResponse);

        ResponseEntity<MediaResponseDto> responseEntity =
                workoutController.uploadMedia(principal, requestDto);

        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody().getId()).isEqualTo(100L);

        verify(workoutService).uploadMedia(6L, requestDto);
    }

    @Test
    void uploadMedia_ShouldPropagateServiceException() {
        CustomUserDetails principal = createPrincipal(6L);

        MockMultipartFile file = new MockMultipartFile(
                "file", "progress.jpg", "image/jpeg", "dummy".getBytes());

        MediaRequestDto requestDto = new MediaRequestDto();
        requestDto.setWorkoutId(60L);
        requestDto.setFile(file);

        when(workoutService.uploadMedia(6L, requestDto))
                .thenThrow(new RuntimeException("Upload failed"));

        assertThatThrownBy(() -> workoutController.uploadMedia(principal, requestDto))
                .isInstanceOf(RuntimeException.class);
    }
}

