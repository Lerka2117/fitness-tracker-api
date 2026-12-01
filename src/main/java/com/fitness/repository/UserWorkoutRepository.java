package com.fitness.repository;

import com.fitness.entity.UserWorkout;
import com.fitness.entity.WorkoutType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface UserWorkoutRepository extends JpaRepository<UserWorkout, Long> {

    @Query("SELECT uw FROM UserWorkout uw WHERE uw.user.id = :userId " +
            "AND (:type IS NULL OR uw.workout.type = :type) " +
            "AND (:dateFrom IS NULL OR uw.date >= :dateFrom) " +
            "AND (:dateTo IS NULL OR uw.date <= :dateTo) " +
            "AND (:minDuration IS NULL OR uw.durationMinutes >= :minDuration) " +
            "AND (:maxDuration IS NULL OR uw.durationMinutes <= :maxDuration)")
    Page<UserWorkout> findByFilters(@Param("userId") Long userId,
                                    @Param("type") WorkoutType type,
                                    @Param("dateFrom") LocalDate dateFrom,
                                    @Param("dateTo") LocalDate dateTo,
                                    @Param("minDuration") Integer minDuration,
                                    @Param("maxDuration") Integer maxDuration,
                                    Pageable pageable);

    boolean existsByIdAndUserId(Long id, Long userId);

}

