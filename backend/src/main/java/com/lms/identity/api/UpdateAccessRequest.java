package com.lms.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateAccessRequest(
        boolean allBranches,
        @NotNull Set<@NotBlank @Size(max = 20) String> branchCodes) {
}