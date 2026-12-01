package com.fitness.service.impl;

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
import com.fitness.exception.TokenRefreshException;
import com.fitness.mapper.WorkoutMapper;
import com.fitness.repository.MediaRepository;
import com.fitness.repository.UserRepository;
import com.fitness.repository.UserWorkoutRepository;
import com.fitness.repository.WorkoutRepository;
import com.fitness.service.WorkoutService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Service
@Transactional
@AllArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {

    private final UserWorkoutRepository userWorkoutRepository;

    private final WorkoutRepository workoutRepository;

    private final MediaRepository mediaRepository;

    private final UserRepository userRepository;

    private final WorkoutMapper workoutMapper;

    @Override
    public PageResponseDto<WorkoutResponseDto> getUserWorkouts(Long userId, WorkoutFilterDto filter) {

        Sort sort = Sort.by(Sort.Direction.fromString(filter.getSortDir()), filter.getSortBy());

        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        Page<UserWorkout> page = userWorkoutRepository.findByFilters(
                userId,
                filter.getType(),
                filter.getDateFrom(),
                filter.getDateTo(),
                filter.getMinDuration(),
                filter.getMaxDuration(),
                pageable
        );

        return PageResponseDto.<WorkoutResponseDto>builder()
                .content(page.map(workoutMapper::toDto).getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .build();
    }

    @Override
    public WorkoutResponseDto getWorkoutById(Long userId, Long workoutId) {

        UserWorkout workout = findWorkoutAndCheckAccess(userId, workoutId);

        return workoutMapper.toDto(workout);
    }

    @Override
    public WorkoutResponseDto createWorkout(Long userId, WorkoutRequestDto dto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new TokenRefreshException("User not found", HttpStatus.NOT_FOUND));

        Workout workout = workoutRepository.findByTitleAndType(dto.getTitle(), dto.getType())
                .orElseGet(() -> workoutRepository.save(new Workout(dto.getTitle(), dto.getType())));

        UserWorkout userWorkout = workoutMapper.toEntity(dto, user, workout);
        userWorkout = userWorkoutRepository.save(userWorkout);

        return workoutMapper.toDto(userWorkout);
    }

    @Override
    public WorkoutResponseDto updateWorkout(Long userId, Long workoutId, WorkoutRequestDto dto) {

        UserWorkout userWorkout = findWorkoutAndCheckAccess(userId, workoutId);

        Workout workout = workoutRepository.findByTitleAndType(dto.getTitle(), dto.getType())
                .orElseGet(() -> workoutRepository.save(new Workout(dto.getTitle(), dto.getType())));

        workoutMapper.updateEntity(userWorkout, dto, workout);
        userWorkout = userWorkoutRepository.save(userWorkout);

        return workoutMapper.toDto(userWorkout);
    }

    @Override
    public void deleteWorkout(Long userId, Long workoutId) {

        userWorkoutRepository.delete(findWorkoutAndCheckAccess(userId, workoutId));
    }

    @Override
    public MediaResponseDto uploadMedia(Long userId, MediaRequestDto dto) {

        UserWorkout workout = findWorkoutAndCheckAccess(userId, dto.getWorkoutId());

        try {

            Media media = new Media();
            media.setFileName(dto.getFile().getOriginalFilename());
            media.setFileType(dto.getFile().getContentType());
            media.setData(dto.getFile().getBytes());
            media.setUserWorkout(workout);

            media = mediaRepository.save(media);


            return MediaResponseDto.builder()
                    .id(media.getId())
                    .fileName(media.getFileName())
                    .fileType(media.getFileType())
                    .workoutId(workout.getId())
                    .uploadDate(media.getUploadDate())
                    .build();

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    private UserWorkout findWorkoutAndCheckAccess(Long userId, Long workoutId) {

        if (!userWorkoutRepository.existsByIdAndUserId(workoutId, userId)) {
            throw new TokenRefreshException("Workout not found or access denied", HttpStatus.NOT_FOUND);
        }

        return userWorkoutRepository.findById(workoutId)
                .orElseThrow(() -> new TokenRefreshException("Workout not found", HttpStatus.NOT_FOUND));
    }
}
