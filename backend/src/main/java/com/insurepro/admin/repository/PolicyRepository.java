package com.insurepro.admin.repository;

import com.insurepro.admin.entity.Policy;
import com.insurepro.admin.entity.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByCustomerCustomerId(Long customerId);

    boolean existsByProductProductId(Long productId);

    Page<Policy> findByPolicyStatus(PolicyStatus policyStatus, Pageable pageable);

    Page<Policy> findByCustomerCustomerId(Long customerId, Pageable pageable);

    @Query("SELECT p FROM Policy p WHERE "
            + "LOWER(p.policyNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Policy> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT p FROM Policy p WHERE p.policyStatus = :status AND "
            + "LOWER(p.policyNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Policy> searchByStatus(@Param("search") String search,
                                @Param("status") PolicyStatus status,
                                Pageable pageable);
}
