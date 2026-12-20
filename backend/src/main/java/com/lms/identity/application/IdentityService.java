package com.lms.identity.application;

import com.lms.common.error.BusinessException;
import com.lms.identity.api.CurrentUser;
import com.lms.identity.api.CurrentUserProvider;
import com.lms.identity.api.IdentityErrorCode;
import com.lms.identity.api.LmsRole;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class IdentityService implements CurrentUserProvider {

    private final UserProvisioner provisioner;

    public IdentityService(UserProvisioner provisioner) {
        this.provisioner = provisioner;
    }

    @Override
    public CurrentUser current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwtAuth) || !auth.isAuthenticated()) {
            throw new BusinessException(IdentityErrorCode.NOT_AUTHENTICATED, "Pengguna belum masuk");
        }
        Set<LmsRole> roles = rolesOf(auth);
        try {
            return provisioner.loadOrCreate(jwtAuth.getToken(), roles);
        } catch (DataIntegrityViolationException e) {
            // Permintaan lain menyediakan pengguna yang sama lebih dulu. Baca ulang satu kali.
            return provisioner.loadOrCreate(jwtAuth.getToken(), roles);
        }
    }

    private static Set<LmsRole> rolesOf(Authentication auth) {
        Set<LmsRole> roles = EnumSet.noneOf(LmsRole.class);
        for (GrantedAuthority authority : auth.getAuthorities()) {
            for (LmsRole role : LmsRole.values()) {
                if (role.authority().equals(authority.getAuthority())) {
                    roles.add(role);
                }
            }
        }
        return roles;
    }
}