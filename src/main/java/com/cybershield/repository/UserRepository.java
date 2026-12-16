package com.cybershield.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cybershield.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user using email during login
    Optional<User> findByEmail(String email);

    // Check whether email is already registered
    boolean existsByEmail(String email);

    long countByRole(com.cybershield.enums.Role role);

}