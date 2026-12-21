package com.lms.customer.api;

import jakarta.validation.constraints.Size;

/** Catatan keputusan KYC. Opsional saat memverifikasi, wajib saat menolak. */
public record KycDecisionRequest(@Size(max = 500) String note) {
}