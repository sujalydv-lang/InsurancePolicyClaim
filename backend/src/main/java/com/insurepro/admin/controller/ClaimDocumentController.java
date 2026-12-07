package com.insurepro.admin.controller;

import com.insurepro.admin.dto.ClaimDocumentRequest;
import com.insurepro.admin.entity.ClaimDocument;
import com.insurepro.admin.service.ClaimDocumentService;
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

@RestController
@RequestMapping("/api/claim-documents")
public class ClaimDocumentController {

    private final ClaimDocumentService documentService;

    public ClaimDocumentController(ClaimDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public ResponseEntity<Page<ClaimDocument>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long claimId) {
        return ResponseEntity.ok(documentService.list(search, page, size, status, claimId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimDocument> getById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ClaimDocument> create(
            @Valid @RequestBody ClaimDocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClaimDocument> update(
            @PathVariable Long id,
            @Valid @RequestBody ClaimDocumentRequest request) {
        return ResponseEntity.ok(documentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
