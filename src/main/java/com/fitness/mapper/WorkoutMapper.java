package com.fitness.mapper;

import com.fitness.dto.workout.WorkoutRequestDto;
import com.fitness.dto.workout.WorkoutResponseDto;
import com.fitness.entity.User;
import com.fitness.entity.UserWorkout;
import com.fitness.entity.Workout;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkoutMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "date", source = "dto.date")
    @Mapping(target = "durationMinutes", source = "dto.durationMinutes")
    @Mapping(target = "caloriesBurned", source = "dto.caloriesBurned")
    @Mapping(target = "notes", source = "dto.notes")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "workout", source = "workout")
    @Mapping(target = "mediaList", ignore = true)
    UserWorkout toEntity(WorkoutRequestDto dto, User user, Workout workout);

    @Mapping(target = "title", source = "entity.workout.title")
    @Mapping(target = "type", source = "entity.workout.type")
    WorkoutResponseDto toDto(UserWorkout entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "date", ignore = true)
    @Mapping(target = "workout", source = "workout")
    @Mapping(target = "mediaList", ignore = true)
    void updateEntity(@MappingTarget UserWorkout entity, WorkoutRequestDto dto, Workout workout);
}
