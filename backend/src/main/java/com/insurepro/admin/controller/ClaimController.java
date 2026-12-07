package com.insurepro.admin.controller;

import com.insurepro.admin.dto.ClaimRequest;
import com.insurepro.admin.entity.Claim;
import com.insurepro.admin.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Claim endpoints. Status changes go through the normal PUT (the request body
 * carries claimStatus) so the status flow SUBMITTED -> UNDER_REVIEW ->
 * APPROVED / REJECTED -> SETTLED is enforced on every update; there is no
 * separate status endpoint, keeping the API at exactly the 20 specified
 * endpoints. ClaimService.updateStatus() is the shared implementation.
 */
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public ResponseEntity<Page<Claim>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(claimService.list(search, page, size, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Claim> getById(@PathVariable Long id) {
        return ResponseEntity.ok(claimService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Claim> create(@Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Claim> update(@PathVariable Long id,
                                        @Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.ok(claimService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        claimService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
