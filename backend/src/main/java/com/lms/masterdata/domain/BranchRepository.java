package com.lms.masterdata.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, UUID> {

    boolean existsByCode(String code);

    Optional<Branch> findByCode(String code);

    List<Branch> findAllByOrderByCodeAsc();

    List<Branch> findAllByActiveTrueOrderByCodeAsc();
}