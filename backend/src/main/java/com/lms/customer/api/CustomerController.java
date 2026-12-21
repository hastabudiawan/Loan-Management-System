package com.lms.customer.api;

import com.lms.common.web.PageResponse;
import com.lms.customer.application.CustomerService;
import com.lms.identity.api.AnyLmsRole;
import jakarta.validation.Valid;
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
@RequestMapping("/api/customers")
public class CustomerController {

    private static final String CAN_WRITE = "hasAnyRole('ADMIN','ANALYST')";

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    @AnyLmsRole
    public PageResponse<CustomerSummary> search(@RequestParam(required = false) String q,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return service.search(q, page, size);
    }

    @PostMapping
    @PreAuthorize(CAN_WRITE)
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest request) {
        return service.register(request);
    }

    @GetMapping("/{id}")
    @AnyLmsRole
    public CustomerResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(CAN_WRITE)
    public CustomerResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateCustomerRequest request) {
        return service.update(id, request);
    }

    /** NIK lengkap. Setiap pemanggilan tercatat di audit log. */
    @GetMapping("/{id}/national-id")
    @PreAuthorize(CAN_WRITE)
    public NationalIdResponse nationalId(@PathVariable UUID id) {
        return service.revealNationalId(id);
    }

    @PostMapping("/{id}/kyc/verify")
    @PreAuthorize(CAN_WRITE)
    public CustomerResponse verifyKyc(@PathVariable UUID id,
                                      @Valid @RequestBody(required = false) KycDecisionRequest request) {
        return service.verifyKyc(id, request == null ? null : request.note());
    }

    @PostMapping("/{id}/kyc/reject")
    @PreAuthorize(CAN_WRITE)
    public CustomerResponse rejectKyc(@PathVariable UUID id, @Valid @RequestBody KycDecisionRequest request) {
        return service.rejectKyc(id, request.note());
    }
}