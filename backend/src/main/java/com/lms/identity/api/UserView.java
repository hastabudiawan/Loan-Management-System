package com.lms.identity.api;

import java.util.Set;
import java.util.UUID;

public record UserView(
        UUID id,
        String username,
        String displayName,
        String email,
        boolean active,
        boolean allBranches,
        Set<String> branchCodes) {
}