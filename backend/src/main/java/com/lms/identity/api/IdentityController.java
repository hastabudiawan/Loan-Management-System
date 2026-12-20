package com.lms.identity.api;

import com.lms.identity.application.AuditTrailService;
import com.lms.identity.application.UserAdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/identity")
public class IdentityController {

    private final CurrentUserProvider currentUserProvider;
    private final UserAdminService userAdmin;
    private final AuditTrailService auditTrail;

    public IdentityController(CurrentUserProvider currentUserProvider, UserAdminService userAdmin,
                              AuditTrailService auditTrail) {
        this.currentUserProvider = currentUserProvider;
        this.userAdmin = userAdmin;
        this.auditTrail = auditTrail;
    }

    @GetMapping("/me")
    public MeResponse me() {
        return MeResponse.from(currentUserProvider.current());
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserView> users() {
        return userAdmin.listUsers();
    }

    @PutMapping("/users/{id}/access")
    @PreAuthorize("hasRole('ADMIN')")
    public UserView updateAccess(@PathVariable UUID id, @Valid @RequestBody UpdateAccessRequest request) {
        return userAdmin.updateAccess(id, request.allBranches(), request.branchCodes());
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuditLogView> auditLogs(@RequestParam(defaultValue = "50") int limit) {
        return auditTrail.latest(limit);
    }
}