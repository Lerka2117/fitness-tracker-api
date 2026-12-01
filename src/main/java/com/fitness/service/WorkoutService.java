package com.fitness.service;

import com.fitness.dto.common.PageResponseDto;
import com.fitness.dto.media.MediaRequestDto;
import com.fitness.dto.media.MediaResponseDto;
import com.fitness.dto.workout.WorkoutFilterDto;
import com.fitness.dto.workout.WorkoutRequestDto;
import com.fitness.dto.workout.WorkoutResponseDto;

public interface WorkoutService {

    PageResponseDto<WorkoutResponseDto> getUserWorkouts(Long userId, WorkoutFilterDto filter);

    WorkoutResponseDto getWorkoutById(Long userId, Long workoutId);

    WorkoutResponseDto createWorkout(Long userId, WorkoutRequestDto dto);

    WorkoutResponseDto updateWorkout(Long userId, Long workoutId, WorkoutRequestDto dto);

    void deleteWorkout(Long userId, Long workoutId);

    MediaResponseDto uploadMedia(Long userId, MediaRequestDto dto);

}
