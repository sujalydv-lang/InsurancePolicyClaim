package com.insurepro.admin.repository;

import com.insurepro.admin.entity.Claim;
import com.insurepro.admin.entity.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    boolean existsByClaimNumber(String claimNumber);

    boolean existsByPolicyPolicyId(Long policyId);

    Page<Claim> findByClaimStatus(ClaimStatus claimStatus, Pageable pageable);

    Page<Claim> findByPolicyPolicyId(Long policyId, Pageable pageable);

    @Query("SELECT c FROM Claim c WHERE "
            + "LOWER(c.claimNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Claim> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT c FROM Claim c WHERE c.claimStatus = :status AND "
            + "LOWER(c.claimNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Claim> searchByStatus(@Param("search") String search,
                               @Param("status") ClaimStatus status,
                               Pageable pageable);
}
