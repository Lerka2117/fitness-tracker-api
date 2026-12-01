package com.fitness.service;

import com.fitness.dto.common.PageResponseDto;
import com.fitness.dto.media.MediaRequestDto;
import com.fitness.dto.media.MediaResponseDto;
import com.fitness.dto.workout.WorkoutFilterDto;
import com.fitness.dto.workout.WorkoutRequestDto;
import com.fitness.dto.workout.WorkoutResponseDto;
import com.fitness.entity.Media;
import com.fitness.entity.User;
import com.fitness.entity.UserWorkout;
import com.fitness.entity.Workout;
import com.fitness.entity.WorkoutType;
import com.fitness.exception.TokenRefreshException;
import com.fitness.mapper.WorkoutMapper;
import com.fitness.repository.MediaRepository;
import com.fitness.repository.UserRepository;
import com.fitness.repository.UserWorkoutRepository;
import com.fitness.repository.WorkoutRepository;
import com.fitness.service.impl.WorkoutServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceImplTest {

    @Mock
    private UserWorkoutRepository userWorkoutRepository;

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkoutMapper workoutMapper;

    @InjectMocks
    private WorkoutServiceImpl workoutService;

    @Test
    void getUserWorkouts_ShouldReturnPageResponse() {
        WorkoutFilterDto filter = new WorkoutFilterDto();
        filter.setSortBy("date");
        filter.setSortDir("desc");

        UserWorkout userWorkout = new UserWorkout();
        Page<UserWorkout> page = new PageImpl<>(List.of(userWorkout));

        when(userWorkoutRepository.findByFilters(
                eq(1L),
                any(),
                any(),
                any(),
                any(),
                any(),
                any())
        ).thenReturn(page);

        WorkoutResponseDto dto = new WorkoutResponseDto();
        dto.setId(10L);
        when(workoutMapper.toDto(userWorkout)).thenReturn(dto);

        PageResponseDto<WorkoutResponseDto> result = workoutService.getUserWorkouts(1L, filter);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(10L);
        verify(userWorkoutRepository).findByFilters(
                eq(1L),
                any(),
                any(),
                any(),
                any(),
                any(),
                any());
    }

    @Test
    void getUserWorkouts_ShouldPropagateRepositoryException() {
        WorkoutFilterDto filter = new WorkoutFilterDto();
        filter.setSortBy("date");
        filter.setSortDir("desc");

        when(userWorkoutRepository.findByFilters(
                eq(1L),
                any(),
                any(),
                any(),
                any(),
                any(),
                any())
        ).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> workoutService.getUserWorkouts(1L, filter))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void getWorkoutById_ShouldReturnWorkout() {
        UserWorkout userWorkout = new UserWorkout();
        userWorkout.setId(20L);

        when(userWorkoutRepository.existsByIdAndUserId(20L, 1L)).thenReturn(true);
        when(userWorkoutRepository.findById(20L)).thenReturn(Optional.of(userWorkout));

        WorkoutResponseDto dto = new WorkoutResponseDto();
        dto.setId(20L);
        when(workoutMapper.toDto(userWorkout)).thenReturn(dto);

        WorkoutResponseDto result = workoutService.getWorkoutById(1L, 20L);

        assertThat(result.getId()).isEqualTo(20L);
    }

    @Test
    void getWorkoutById_ShouldThrowWhenNotFoundOrNoAccess() {
        when(userWorkoutRepository.existsByIdAndUserId(99L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> workoutService.getWorkoutById(1L, 99L))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void createWorkout_ShouldCreateAndReturnWorkout() {
        WorkoutRequestDto request = new WorkoutRequestDto();
        request.setTitle("Run");
        request.setType(WorkoutType.CARDIO);
        request.setDate(LocalDate.now().minusDays(1));
        request.setDurationMinutes(30);

        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Workout workout = new Workout("Run", WorkoutType.CARDIO);
        when(workoutRepository.findByTitleAndType("Run", WorkoutType.CARDIO))
                .thenReturn(Optional.of(workout));

        UserWorkout userWorkout = new UserWorkout();
        userWorkout.setId(10L);
        when(workoutMapper.toEntity(request, user, workout)).thenReturn(userWorkout);
        when(userWorkoutRepository.save(userWorkout)).thenReturn(userWorkout);

        WorkoutResponseDto responseDto = new WorkoutResponseDto();
        responseDto.setId(10L);
        when(workoutMapper.toDto(userWorkout)).thenReturn(responseDto);

        WorkoutResponseDto result = workoutService.createWorkout(1L, request);

        assertThat(result.getId()).isEqualTo(10L);
        verify(userRepository).findById(1L);
        verify(userWorkoutRepository).save(userWorkout);
    }

    @Test
    void createWorkout_ShouldThrowWhenUserNotFound() {
        WorkoutRequestDto request = new WorkoutRequestDto();
        request.setTitle("Run");
        request.setType(WorkoutType.CARDIO);
        request.setDate(LocalDate.now().minusDays(1));
        request.setDurationMinutes(30);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.createWorkout(1L, request))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void updateWorkout_ShouldUpdateAndReturnWorkout() {
        WorkoutRequestDto request = new WorkoutRequestDto();
        request.setTitle("Updated");
        request.setType(WorkoutType.STRENGTH);
        request.setDate(LocalDate.now().minusDays(2));
        request.setDurationMinutes(45);

        UserWorkout existing = new UserWorkout();
        existing.setId(20L);

        when(userWorkoutRepository.existsByIdAndUserId(20L, 1L)).thenReturn(true);
        when(userWorkoutRepository.findById(20L)).thenReturn(Optional.of(existing));

        Workout workout = new Workout("Updated", WorkoutType.STRENGTH);
        when(workoutRepository.findByTitleAndType("Updated", WorkoutType.STRENGTH))
                .thenReturn(Optional.of(workout));

        UserWorkout saved = new UserWorkout();
        saved.setId(20L);
        when(userWorkoutRepository.save(existing)).thenReturn(saved);

        WorkoutResponseDto responseDto = new WorkoutResponseDto();
        responseDto.setId(20L);
        when(workoutMapper.toDto(saved)).thenReturn(responseDto);

        WorkoutResponseDto result = workoutService.updateWorkout(1L, 20L, request);

        assertThat(result.getId()).isEqualTo(20L);
        verify(workoutMapper).updateEntity(existing, request, workout);
    }

    @Test
    void updateWorkout_ShouldThrowWhenNoAccess() {
        WorkoutRequestDto request = new WorkoutRequestDto();
        request.setTitle("Updated");
        request.setType(WorkoutType.STRENGTH);
        request.setDate(LocalDate.now().minusDays(2));
        request.setDurationMinutes(45);

        when(userWorkoutRepository.existsByIdAndUserId(20L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> workoutService.updateWorkout(1L, 20L, request))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void deleteWorkout_ShouldDeleteWorkout() {
        UserWorkout existing = new UserWorkout();
        existing.setId(30L);

        when(userWorkoutRepository.existsByIdAndUserId(30L, 1L)).thenReturn(true);
        when(userWorkoutRepository.findById(30L)).thenReturn(Optional.of(existing));

        workoutService.deleteWorkout(1L, 30L);

        verify(userWorkoutRepository).delete(existing);
    }

    @Test
    void deleteWorkout_ShouldThrowWhenNoAccess() {
        when(userWorkoutRepository.existsByIdAndUserId(30L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> workoutService.deleteWorkout(1L, 30L))
                .isInstanceOf(TokenRefreshException.class);
    }

    @Test
    void uploadMedia_ShouldSaveMediaAndReturnResponse() throws IOException {
        MediaRequestDto request = new MediaRequestDto();
        request.setWorkoutId(40L);
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", "content".getBytes());
        request.setFile(file);

        UserWorkout workout = new UserWorkout();
        workout.setId(40L);

        when(userWorkoutRepository.existsByIdAndUserId(40L, 1L)).thenReturn(true);
        when(userWorkoutRepository.findById(40L)).thenReturn(Optional.of(workout));

        Media media = new Media();
        media.setId(100L);
        media.setFileName("photo.jpg");
        media.setFileType("image/jpeg");
        when(mediaRepository.save(any(Media.class))).thenReturn(media);

        MediaResponseDto result = workoutService.uploadMedia(1L, request);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getFileName()).isEqualTo("photo.jpg");
        verify(mediaRepository).save(any(Media.class));
    }

    @Test
    void uploadMedia_ShouldThrowWhenIoException() throws IOException {
        MediaRequestDto request = new MediaRequestDto();
        request.setWorkoutId(50L);

        MockMultipartFile file = mock(MockMultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("photo.jpg");
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenThrow(new IOException("IO error"));
        request.setFile(file);

        UserWorkout workout = new UserWorkout();
        workout.setId(50L);

        when(userWorkoutRepository.existsByIdAndUserId(50L, 1L)).thenReturn(true);
        when(userWorkoutRepository.findById(50L)).thenReturn(Optional.of(workout));

        assertThatThrownBy(() -> workoutService.uploadMedia(1L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to upload file");
    }
}

