package com.ticketease.repository;

import com.ticketease.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username); // Fetch user by username (may not exist)- optional // Optional is used because the user may not exist, preventing NullPointerException

    boolean existsByUsername(String username);  // Check if username exists in DB
}












// Spring creates the repository object at runtime; we only use it to fetch entities