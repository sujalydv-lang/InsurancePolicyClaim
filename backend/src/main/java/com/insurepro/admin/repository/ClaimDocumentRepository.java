package com.insurepro.admin.repository;

import com.insurepro.admin.entity.ClaimDocument;
import com.insurepro.admin.entity.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {

    Page<ClaimDocument> findByClaimClaimId(Long claimId, Pageable pageable);

    Page<ClaimDocument> findByVerificationStatus(VerificationStatus verificationStatus,
                                                 Pageable pageable);

    @Query("SELECT d FROM ClaimDocument d WHERE "
            + "LOWER(d.documentType) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(d.documentReference) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<ClaimDocument> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT d FROM ClaimDocument d WHERE d.verificationStatus = :status AND ("
            + "LOWER(d.documentType) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(d.documentReference) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<ClaimDocument> searchByStatus(@Param("search") String search,
                                       @Param("status") VerificationStatus status,
                                       Pageable pageable);
}
