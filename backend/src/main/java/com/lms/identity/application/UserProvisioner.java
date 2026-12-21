package com.lms.identity.application;

import com.lms.common.error.BusinessException;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.api.CurrentUser;
import com.lms.identity.api.IdentityErrorCode;
import com.lms.identity.api.LmsRole;
import com.lms.identity.domain.AppUser;
import com.lms.identity.domain.AppUserRepository;
import java.util.Set;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProvisioner {

    private final AppUserRepository users;
    private final AuditTrail auditTrail;

    public UserProvisioner(AppUserRepository users, AuditTrail auditTrail) {
        this.users = users;
        this.auditTrail = auditTrail;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CurrentUser loadOrCreate(Jwt jwt, Set<LmsRole> roles) {
        AppUser user = users.findByKeycloakSubject(jwt.getSubject()).orElseGet(() -> create(jwt));
        if (!user.isActive()) {
            throw new BusinessException(IdentityErrorCode.USER_INACTIVE,
                    "Akun Anda dinonaktifkan. Hubungi administrator.");
        }
        return new CurrentUser(
                user.getId(), user.getKeycloakSubject(), user.getUsername(), user.getDisplayName(),
                roles, user.isAllBranches(), user.getBranchCodes());
    }

    private AppUser create(Jwt jwt) {
        String username = firstNonBlank(jwt.getClaimAsString("preferred_username"), jwt.getSubject());
        AppUser user = AppUser.provision(
                jwt.getSubject(), username, jwt.getClaimAsString("name"), jwt.getClaimAsString("email"));
        // saveAndFlush agar pelanggaran batasan unik muncul sekarang, bukan saat commit
        users.saveAndFlush(user);
        auditTrail.record("USER_PROVISIONED", "AppUser", user.getId().toString(), "username=" + username);
        return user;
    }

    private static String firstNonBlank(String first, String second) {
        return first != null && !first.isBlank() ? first : second;
    }
}