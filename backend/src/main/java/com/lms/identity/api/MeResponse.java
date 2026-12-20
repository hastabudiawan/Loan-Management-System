package com.lms.identity.api;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public record MeResponse(
        String username,
        String displayName,
        Set<String> roles,
        boolean allBranches,
        Set<String> branchCodes) {

    public static MeResponse from(CurrentUser user) {
        return new MeResponse(
                user.username(),
                user.displayName(),
                user.roles().stream().map(Enum::name).collect(Collectors.toCollection(TreeSet::new)),
                user.allBranches(),
                new TreeSet<>(user.branchCodes()));
    }
}