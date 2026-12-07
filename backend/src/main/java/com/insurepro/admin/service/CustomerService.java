package com.insurepro.admin.service;

import com.insurepro.admin.dto.CustomerRequest;
import com.insurepro.admin.entity.Customer;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.CustomerRepository;
import com.insurepro.admin.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;

    public CustomerService(CustomerRepository customerRepository,
                           PolicyRepository policyRepository) {
        this.customerRepository = customerRepository;
        this.policyRepository = policyRepository;
    }

    @Transactional(readOnly = true)
    public Page<Customer> list(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (search != null && !search.isBlank()) {
            return customerRepository.search(search.trim(), pageable);
        }
        return customerRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Customer not found with id: " + id));
    }

    public Customer create(CustomerRequest request) {
        if (customerRepository.existsByCustomerCode(request.getCustomerCode())) {
            throw ApiException.conflict(
                    "Customer code already exists: " + request.getCustomerCode());
        }
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw ApiException.conflict(
                    "Customer email already exists: " + request.getEmail());
        }
        if (customerRepository.existsByPhone(request.getPhone())) {
            throw ApiException.conflict(
                    "Customer phone already exists: " + request.getPhone());
        }
        Customer customer = new Customer();
        apply(request, customer);
        return customerRepository.save(customer);
    }

    public Customer update(Long id, CustomerRequest request) {
        Customer customer = getById(id);
        if (!customer.getCustomerCode().equals(request.getCustomerCode())
                && customerRepository.existsByCustomerCode(request.getCustomerCode())) {
            throw ApiException.conflict(
                    "Customer code already exists: " + request.getCustomerCode());
        }
        if (!customer.getEmail().equals(request.getEmail())
                && customerRepository.existsByEmail(request.getEmail())) {
            throw ApiException.conflict(
                    "Customer email already exists: " + request.getEmail());
        }
        if (!customer.getPhone().equals(request.getPhone())
                && customerRepository.existsByPhone(request.getPhone())) {
            throw ApiException.conflict(
                    "Customer phone already exists: " + request.getPhone());
        }
        apply(request, customer);
        return customerRepository.save(customer);
    }

    public void delete(Long id) {
        Customer customer = getById(id);
        if (policyRepository.existsByCustomerCustomerId(id)) {
            throw ApiException.badRequest(
                    "Cannot delete customer " + customer.getCustomerCode()
                            + " because policies exist for this customer. "
                            + "Retain the customer record to keep policy history.");
        }
        customerRepository.delete(customer);
    }

    private void apply(CustomerRequest request, Customer customer) {
        customer.setCustomerCode(request.getCustomerCode());
        customer.setFullName(request.getFullName());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
    }
}
