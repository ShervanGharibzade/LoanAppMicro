package org.fl.authservice.repository;

import org.fl.authservice.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Lazy;
import org.springframework.stereotype.Repository;

import java.awt.image.BufferedImageOp;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String normalize);

    Optional<User> findById(UUID userId);
}
