package com.lms.masterdata.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Permintaan membuat atau mengubah cabang. {@code code} wajib saat membuat dan tidak dapat diubah
 * (bila dikirim saat memperbarui, harus sama dengan yang ada). {@code version} wajib saat memperbarui.
 * {@code active} yang tidak dikirim berarti aktif saat membuat, dan tidak berubah saat memperbarui.
 */
public record BranchRequest(
        @Pattern(regexp = "^[A-Z0-9_-]{2,20}$",
                message = "Kode cabang: 2-20 karakter huruf besar, angka, _ atau -") String code,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 500) String address,
        @Size(max = 100) String city,
        Boolean active,
        Long version) {
}