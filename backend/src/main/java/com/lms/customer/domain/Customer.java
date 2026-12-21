package com.lms.customer.domain;

import com.lms.common.audit.BaseEntity;
import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.money.Money;
import com.lms.common.money.MoneyAttributeConverter;
import com.lms.customer.api.KycStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(schema = "customer", name = "customer")
public class Customer extends BaseEntity {

    /** NIK dalam bentuk terenkripsi, hash untuk pencarian, dan empat digit terakhir untuk ditampilkan. */
    public record NationalIdData(String ciphertext, String hash, String last4) {
    }

    /** NPWP dalam bentuk terenkripsi dan empat digit terakhir untuk ditampilkan. */
    public record TaxIdData(String ciphertext, String last4) {
    }

    /** Data profil yang boleh diubah. */
    public record Profile(
            String fullName,
            String birthPlace,
            LocalDate birthDate,
            String phone,
            String email,
            String address,
            String city,
            TaxIdData taxId,
            String occupation,
            String employerName,
            Money monthlyIncome) {
    }

    @Column(name = "customer_number", nullable = false, updatable = false, length = 20)
    private String customerNumber;

    @Column(name = "national_id_encrypted", nullable = false, updatable = false, columnDefinition = "text")
    private String nationalIdEncrypted;

    @Column(name = "national_id_hash", nullable = false, updatable = false, length = 64)
    private String nationalIdHash;

    @Column(name = "national_id_last4", nullable = false, updatable = false, length = 4)
    private String nationalIdLast4;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "birth_place", length = 100)
    private String birthPlace;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "tax_id_encrypted", columnDefinition = "text")
    private String taxIdEncrypted;

    @Column(name = "tax_id_last4", length = 4)
    private String taxIdLast4;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "employer_name", length = 200)
    private String employerName;

    @Convert(converter = MoneyAttributeConverter.class)
    @Column(name = "monthly_income", precision = 19, scale = 2)
    private Money monthlyIncome;

    @Column(name = "branch_code", nullable = false, updatable = false, length = 20)
    private String branchCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false, length = 20)
    private KycStatus kycStatus = KycStatus.PENDING;

    @Column(name = "kyc_decided_at")
    private Instant kycDecidedAt;

    @Column(name = "kyc_decided_by", length = 100)
    private String kycDecidedBy;

    @Column(name = "kyc_note", length = 500)
    private String kycNote;

    protected Customer() {
    }

    public static Customer register(String customerNumber, String branchCode, NationalIdData nationalId,
                                    Profile profile) {
        Customer customer = new Customer();
        customer.customerNumber = customerNumber;
        customer.branchCode = branchCode;
        customer.nationalIdEncrypted = nationalId.ciphertext();
        customer.nationalIdHash = nationalId.hash();
        customer.nationalIdLast4 = nationalId.last4();
        customer.applyProfile(profile);
        return customer;
    }

    /**
     * Mengganti profil. Bila nama, tempat lahir, atau tanggal lahir berubah, KYC yang sudah diputuskan
     * dikembalikan ke PENDING karena identitas yang diverifikasi sudah berbeda.
     *
     * @return true bila KYC dikembalikan ke PENDING
     */
    public boolean updateProfile(Profile profile) {
        boolean identityChanged = !Objects.equals(fullName, profile.fullName())
                || !Objects.equals(birthPlace, profile.birthPlace())
                || !Objects.equals(birthDate, profile.birthDate());
        applyProfile(profile);
        if (identityChanged && kycStatus != KycStatus.PENDING) {
            kycStatus = KycStatus.PENDING;
            kycDecidedAt = null;
            kycDecidedBy = null;
            kycNote = null;
            return true;
        }
        return false;
    }

    /** Memverifikasi KYC. Pemverifikasi tidak boleh orang yang membuat data nasabah (prinsip empat mata). */
    public void verifyKyc(String verifier, Instant at, String note) {
        if (kycStatus == KycStatus.VERIFIED) {
            throw rule("KYC nasabah sudah terverifikasi");
        }
        if (verifier == null || verifier.equals(getCreatedBy())) {
            throw rule("Pemverifikasi tidak boleh orang yang sama dengan pembuat data nasabah (prinsip empat mata)");
        }
        kycStatus = KycStatus.VERIFIED;
        kycDecidedAt = at;
        kycDecidedBy = verifier;
        kycNote = blankToNull(note);
    }

    public void rejectKyc(String rejector, Instant at, String reason) {
        if (reason == null || reason.isBlank()) {
            throw rule("Alasan penolakan wajib diisi");
        }
        if (kycStatus == KycStatus.REJECTED) {
            throw rule("KYC nasabah sudah ditolak");
        }
        kycStatus = KycStatus.REJECTED;
        kycDecidedAt = at;
        kycDecidedBy = rejector;
        kycNote = reason.trim();
    }

    private void applyProfile(Profile profile) {
        this.fullName = profile.fullName();
        this.birthPlace = profile.birthPlace();
        this.birthDate = profile.birthDate();
        this.phone = profile.phone();
        this.email = profile.email();
        this.address = profile.address();
        this.city = profile.city();
        this.taxIdEncrypted = profile.taxId() == null ? null : profile.taxId().ciphertext();
        this.taxIdLast4 = profile.taxId() == null ? null : profile.taxId().last4();
        this.occupation = profile.occupation();
        this.employerName = profile.employerName();
        this.monthlyIncome = profile.monthlyIncome();
    }

    private static BusinessException rule(String message) {
        return new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, message);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public String getCustomerNumber() {
        return customerNumber;
    }

    public String getNationalIdEncrypted() {
        return nationalIdEncrypted;
    }

    public String getNationalIdHash() {
        return nationalIdHash;
    }

    public String getNationalIdLast4() {
        return nationalIdLast4;
    }

    public String getFullName() {
        return fullName;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getTaxIdLast4() {
        return taxIdLast4;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getEmployerName() {
        return employerName;
    }

    public Money getMonthlyIncome() {
        return monthlyIncome;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public KycStatus getKycStatus() {
        return kycStatus;
    }

    public Instant getKycDecidedAt() {
        return kycDecidedAt;
    }

    public String getKycDecidedBy() {
        return kycDecidedBy;
    }

    public String getKycNote() {
        return kycNote;
    }
}