package com.fitness.repository;

import com.fitness.entity.Workout;
import com.fitness.entity.WorkoutType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    Optional<Workout> findByTitleAndType(String title, WorkoutType type);
}
