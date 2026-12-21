package com.lms.masterdata.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsByCode(String code);

    List<Product> findAllByOrderByCodeAsc();

    List<Product> findAllByActiveTrueOrderByCodeAsc();
}