package com.lms.masterdata.api;

import com.lms.identity.api.AnyLmsRole;
import com.lms.masterdata.application.MasterDataService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/master-data")
public class MasterDataController {

    private final MasterDataService service;

    public MasterDataController(MasterDataService service) {
        this.service = service;
    }

    @GetMapping("/branches")
    @AnyLmsRole
    public List<BranchView> branches(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return service.listBranches(includeInactive);
    }

    @PostMapping("/branches")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public BranchView createBranch(@Valid @RequestBody BranchRequest request) {
        return service.createBranch(request);
    }

    @PutMapping("/branches/{code}")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchView updateBranch(@PathVariable String code, @Valid @RequestBody BranchRequest request) {
        return service.updateBranch(code, request);
    }

    @GetMapping("/products")
    @AnyLmsRole
    public List<ProductView> products(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return service.listProducts(includeInactive);
    }

    @GetMapping("/products/{id}")
    @AnyLmsRole
    public ProductView product(@PathVariable UUID id) {
        return service.getProduct(id);
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductView createProduct(@Valid @RequestBody ProductRequest request) {
        return service.createProduct(request);
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductView updateProduct(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        return service.updateProduct(id, request);
    }
}