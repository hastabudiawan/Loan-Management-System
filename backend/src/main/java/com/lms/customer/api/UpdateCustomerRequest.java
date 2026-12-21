package com.lms.customer.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Mengganti seluruh profil. Field opsional yang tidak dikirim (misalnya NPWP) dikosongkan. NIK dan cabang tidak dapat diubah. */
public record UpdateCustomerRequest(
        @NotNull Long version,
        @NotBlank @Size(max = 200) String fullName,
        @Size(max = 100) String birthPlace,
        @NotNull @Past(message = "Tanggal lahir harus di masa lalu") LocalDate birthDate,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Nomor telepon: 8-15 digit, boleh diawali +") String phone,
        @Email @Size(max = 200) String email,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 25) String taxId,
        @Size(max = 100) String occupation,
        @Size(max = 200) String employerName,
        @DecimalMin("0") @Digits(integer = 17, fraction = 2) BigDecimal monthlyIncome) {
}