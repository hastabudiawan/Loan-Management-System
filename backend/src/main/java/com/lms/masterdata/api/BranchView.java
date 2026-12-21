package com.lms.masterdata.api;

import java.util.UUID;

public record BranchView(
        UUID id,
        Long version,
        String code,
        String name,
        String address,
        String city,
        boolean active) {
}