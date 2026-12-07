package com.insurepro.admin.service;

import com.insurepro.admin.dto.InsuranceProductRequest;
import com.insurepro.admin.entity.InsuranceProduct;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.InsuranceProductRepository;
import com.insurepro.admin.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InsuranceProductService {

    private final InsuranceProductRepository productRepository;
    private final PolicyRepository policyRepository;

    public InsuranceProductService(InsuranceProductRepository productRepository,
                                   PolicyRepository policyRepository) {
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
    }

    /**
     * @param status "active" or "inactive" when supplied; anything else is a 400.
     */
    @Transactional(readOnly = true)
    public Page<InsuranceProduct> list(String search, int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size);
        Boolean active = parseActive(status);
        boolean hasSearch = search != null && !search.isBlank();
        if (hasSearch && active != null) {
            return productRepository.searchByActive(search.trim(), active, pageable);
        }
        if (hasSearch) {
            return productRepository.search(search.trim(), pageable);
        }
        if (active != null) {
            return productRepository.findByActive(active, pageable);
        }
        return productRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public InsuranceProduct getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound(
                        "Insurance product not found with id: " + id));
    }

    public InsuranceProduct create(InsuranceProductRequest request) {
        if (productRepository.existsByProductCode(request.getProductCode())) {
            throw ApiException.conflict(
                    "Product code already exists: " + request.getProductCode());
        }
        InsuranceProduct product = new InsuranceProduct();
        apply(request, product);
        return productRepository.save(product);
    }

    public InsuranceProduct update(Long id, InsuranceProductRequest request) {
        InsuranceProduct product = getById(id);
        if (!product.getProductCode().equals(request.getProductCode())
                && productRepository.existsByProductCode(request.getProductCode())) {
            throw ApiException.conflict(
                    "Product code already exists: " + request.getProductCode());
        }
        apply(request, product);
        return productRepository.save(product);
    }

    public void delete(Long id) {
        InsuranceProduct product = getById(id);
        if (policyRepository.existsByProductProductId(id)) {
            throw ApiException.badRequest(
                    "Cannot delete product " + product.getProductCode()
                            + " because policies exist under this product. "
                            + "Deactivate the product (active = false) instead.");
        }
        productRepository.delete(product);
    }

    private void apply(InsuranceProductRequest request, InsuranceProduct product) {
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setInsuranceType(request.getInsuranceType());
        product.setDescription(request.getDescription());
        product.setBasePremium(request.getBasePremium());
        product.setActive(request.getActive() == null ? true : request.getActive());
    }

    private Boolean parseActive(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        if (status.equalsIgnoreCase("active")) {
            return true;
        }
        if (status.equalsIgnoreCase("inactive")) {
            return false;
        }
        throw ApiException.badRequest(
                "Invalid status '" + status + "'. Allowed values: active, inactive.");
    }
}
