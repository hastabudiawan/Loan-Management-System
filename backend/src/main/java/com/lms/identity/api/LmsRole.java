package com.lms.identity.api;

import java.util.Optional;

/** Peran yang dikenal LMS. Nama peran sama persis dengan peran realm di Keycloak. */
public enum LmsRole {
    ADMIN,
    ANALYST,
    APPROVER,
    FINANCE,
    COLLECTOR;

    /** Nama otoritas di Spring Security. */
    public String authority() {
        return "ROLE_" + name();
    }

    public static Optional<LmsRole> fromName(String name) {
        for (LmsRole role : values()) {
            if (role.name().equals(name)) {
                return Optional.of(role);
            }
        }
        return Optional.empty();
    }
}