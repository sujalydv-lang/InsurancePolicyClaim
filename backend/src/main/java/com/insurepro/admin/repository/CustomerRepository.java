package com.insurepro.admin.repository;

import com.insurepro.admin.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByCustomerCode(String customerCode);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    @Query("SELECT c FROM Customer c WHERE "
            + "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Customer> search(@Param("search") String search, Pageable pageable);
}
