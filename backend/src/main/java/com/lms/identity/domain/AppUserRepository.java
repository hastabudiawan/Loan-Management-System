package com.lms.identity.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    @EntityGraph(attributePaths = "branchCodes")
    Optional<AppUser> findByKeycloakSubject(String keycloakSubject);

    @EntityGraph(attributePaths = "branchCodes")
    List<AppUser> findAllByOrderByUsernameAsc();
}