package com.skillswap.dao;

import java.util.Optional;
import com.skillswap.model.User;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Login DAO Interface
 * Author: Kuvam
 * Description: Data Access Object interface for user registration and authentication operations.
 */
public interface UserDAO {

    /**
     * Inserts a new user record.
     */
    int createUser(User user);

    /**
     * Finds a user by unique username.
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by unique email.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a username already exists.
     */
    boolean existsByUsername(String username);

    /**
     * Checks if an email already exists.
     */
    boolean existsByEmail(String email);
}
