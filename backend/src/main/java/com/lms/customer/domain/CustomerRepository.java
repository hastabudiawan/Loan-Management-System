package com.lms.customer.domain;

import java.util.Collection;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    boolean existsByNationalIdHash(String nationalIdHash);

    @Query(value = "select nextval('customer.customer_number_seq')", nativeQuery = true)
    long nextCustomerNumber();

    /** Pencarian di semua cabang: nama (sebagian), nomor nasabah (persis), atau hash NIK (persis). */
    @Query("""
            select c from Customer c
            where (lower(c.fullName) like :pattern escape '!'
                   or c.customerNumber = :exact
                   or c.nationalIdHash = :hash)
            """)
    Page<Customer> search(@Param("pattern") String pattern, @Param("exact") String exact,
                          @Param("hash") String hash, Pageable pageable);

    /** Pencarian yang sama, dibatasi pada cabang tertentu. */
    @Query("""
            select c from Customer c
            where (lower(c.fullName) like :pattern escape '!'
                   or c.customerNumber = :exact
                   or c.nationalIdHash = :hash)
              and c.branchCode in :branchCodes
            """)
    Page<Customer> searchInBranches(@Param("pattern") String pattern, @Param("exact") String exact,
                                    @Param("hash") String hash, @Param("branchCodes") Collection<String> branchCodes,
                                    Pageable pageable);
}