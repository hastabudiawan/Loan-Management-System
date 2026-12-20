package com.lms.identity.api;

import java.util.Set;
import java.util.UUID;

/** Pengguna yang sedang masuk, lengkap dengan peran dan cakupan cabangnya. */
public record CurrentUser(
        UUID id,
        String subject,
        String username,
        String displayName,
        Set<LmsRole> roles,
        boolean allBranches,
        Set<String> branchCodes) {

    public CurrentUser {
        roles = Set.copyOf(roles);
        branchCodes = Set.copyOf(branchCodes);
    }

    public boolean hasRole(LmsRole role) {
        return roles.contains(role);
    }

    /** Dipakai modul lain untuk membatasi data per cabang. */
    public boolean canAccessBranch(String branchCode) {
        return allBranches || branchCodes.contains(branchCode);
    }
}