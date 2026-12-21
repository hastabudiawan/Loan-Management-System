package com.lms.customer.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Antarmuka untuk modul lain. Tidak memeriksa hak akses cabang: pemanggil wajib membandingkan
 * {@link CustomerSummary#branchCode()} dengan {@code CurrentUser.canAccessBranch(...)}.
 */
public interface CustomerLookup {

    Optional<CustomerSummary> findSummary(UUID id);
}