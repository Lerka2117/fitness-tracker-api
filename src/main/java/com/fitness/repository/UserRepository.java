package com.fitness.repository;

import com.fitness.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u JOIN FETCH u.userCredentials WHERE u.userCredentials.email = :email")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);
}
