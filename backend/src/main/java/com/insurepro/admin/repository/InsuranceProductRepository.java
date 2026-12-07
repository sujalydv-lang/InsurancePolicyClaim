package com.insurepro.admin.repository;

import com.insurepro.admin.entity.InsuranceProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {

    boolean existsByProductCode(String productCode);

    Page<InsuranceProduct> findByActive(Boolean active, Pageable pageable);

    @Query("SELECT p FROM InsuranceProduct p WHERE "
            + "LOWER(p.productName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.insuranceType) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<InsuranceProduct> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT p FROM InsuranceProduct p WHERE p.active = :active AND ("
            + "LOWER(p.productName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.insuranceType) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<InsuranceProduct> searchByActive(@Param("search") String search,
                                          @Param("active") Boolean active,
                                          Pageable pageable);
}
