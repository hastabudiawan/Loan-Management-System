package com.lms.customer.application;

import com.lms.common.crypto.BlindIndex;
import com.lms.common.crypto.FieldCipher;
import com.lms.common.crypto.PiiMasking;
import com.lms.common.error.BusinessException;
import com.lms.common.error.NotFoundException;
import com.lms.common.money.Money;
import com.lms.common.web.PageResponse;
import com.lms.customer.api.CreateCustomerRequest;
import com.lms.customer.api.CustomerErrorCode;
import com.lms.customer.api.CustomerLookup;
import com.lms.customer.api.CustomerResponse;
import com.lms.customer.api.CustomerSummary;
import com.lms.customer.api.NationalIdResponse;
import com.lms.customer.api.UpdateCustomerRequest;
import com.lms.customer.domain.Customer;
import com.lms.customer.domain.CustomerRepository;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.api.CurrentUser;
import com.lms.identity.api.CurrentUserProvider;
import com.lms.masterdata.api.BranchCatalog;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService implements CustomerLookup {

    private static final int MAX_PAGE_SIZE = 100;

    private final CustomerRepository customers;
    private final FieldCipher cipher;
    private final BlindIndex blindIndex;
    private final CurrentUserProvider currentUser;
    private final BranchCatalog branches;
    private final AuditTrail auditTrail;
    private final Clock clock;

    public CustomerService(CustomerRepository customers, FieldCipher cipher, BlindIndex blindIndex,
                           CurrentUserProvider currentUser, BranchCatalog branches, AuditTrail auditTrail,
                           Clock clock) {
        this.customers = customers;
        this.cipher = cipher;
        this.blindIndex = blindIndex;
        this.currentUser = currentUser;
        this.branches = branches;
        this.auditTrail = auditTrail;
        this.clock = clock;
    }

    @Transactional
    public CustomerResponse register(CreateCustomerRequest request) {
        CurrentUser user = currentUser.current();
        String branchCode = request.branchCode().trim().toUpperCase(Locale.ROOT);
        // Hak akses diperiksa lebih dulu agar keberadaan cabang lain tidak terbongkar
        if (!user.canAccessBranch(branchCode)) {
            throw new BusinessException(CustomerErrorCode.BRANCH_NOT_ALLOWED,
                    "Anda tidak memiliki akses ke cabang " + branchCode);
        }
        if (!branches.isActive(branchCode)) {
            throw new BusinessException(CustomerErrorCode.BRANCH_INVALID,
                    "Cabang tidak ditemukan atau tidak aktif: " + branchCode);
        }

        String nationalId = request.nationalId().trim();
        String hash = blindIndex.hash(nationalId);
        if (customers.existsByNationalIdHash(hash)) {
            throw new BusinessException(CustomerErrorCode.DUPLICATE_NATIONAL_ID, "NIK sudah terdaftar");
        }

        String customerNumber = String.format("C%08d", customers.nextCustomerNumber());
        Customer customer = Customer.register(
                customerNumber, branchCode,
                new Customer.NationalIdData(cipher.encrypt(nationalId), hash, last4(nationalId)),
                toProfile(request.fullName(), request.birthPlace(), request.birthDate(), request.phone(),
                        request.email(), request.address(), request.city(), request.taxId(), request.occupation(),
                        request.employerName(), request.monthlyIncome()));
        customers.saveAndFlush(customer);

        auditTrail.record("CUSTOMER_REGISTERED", "Customer", String.valueOf(customer.getId()),
                "customerNumber=" + customerNumber + ", cabang=" + branchCode);
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse update(UUID id, UpdateCustomerRequest request) {
        Customer customer = loadAccessible(id);
        customer.requireVersion(request.version());
        boolean kycReset = customer.updateProfile(toProfile(
                request.fullName(), request.birthPlace(), request.birthDate(), request.phone(), request.email(),
                request.address(), request.city(), request.taxId(), request.occupation(), request.employerName(),
                request.monthlyIncome()));
        customers.saveAndFlush(customer);

        auditTrail.record("CUSTOMER_UPDATED", "Customer", id.toString(),
                "customerNumber=" + customer.getCustomerNumber()
                        + (kycReset ? "; KYC dikembalikan ke PENDING karena data identitas berubah" : ""));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {
        return toResponse(loadAccessible(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerSummary> search(String query, int page, int size) {
        CurrentUser user = currentUser.current();
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        if (!user.allBranches() && user.branchCodes().isEmpty()) {
            return PageResponse.empty(safePage, safeSize);
        }

        String term = query == null ? "" : query.trim();
        String pattern = "%" + escapeLike(term.toLowerCase(Locale.ROOT)) + "%";
        String hash = term.matches("[0-9]{16}") ? blindIndex.hash(term) : "";
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Order.asc("fullName"), Sort.Order.asc("customerNumber")));

        Page<Customer> result = user.allBranches()
                ? customers.search(pattern, term, hash, pageable)
                : customers.searchInBranches(pattern, term, hash, user.branchCodes(), pageable);
        return PageResponse.from(result, CustomerService::toSummary);
    }

    /** Menampilkan NIK lengkap. Setiap pemanggilan tercatat di audit log. */
    @Transactional
    public NationalIdResponse revealNationalId(UUID id) {
        Customer customer = loadAccessible(id);
        auditTrail.record("CUSTOMER_NATIONAL_ID_VIEWED", "Customer", id.toString(),
                "customerNumber=" + customer.getCustomerNumber());
        return new NationalIdResponse(cipher.decrypt(customer.getNationalIdEncrypted()));
    }

    @Transactional
    public CustomerResponse verifyKyc(UUID id, String note) {
        CurrentUser user = currentUser.current();
        Customer customer = loadAccessible(id, user);
        customer.verifyKyc(user.username(), Instant.now(clock), note);
        customers.saveAndFlush(customer);
        auditTrail.record("CUSTOMER_KYC_VERIFIED", "Customer", id.toString(),
                "customerNumber=" + customer.getCustomerNumber());
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse rejectKyc(UUID id, String reason) {
        CurrentUser user = currentUser.current();
        Customer customer = loadAccessible(id, user);
        customer.rejectKyc(user.username(), Instant.now(clock), reason);
        customers.saveAndFlush(customer);
        auditTrail.record("CUSTOMER_KYC_REJECTED", "Customer", id.toString(),
                "customerNumber=" + customer.getCustomerNumber());
        return toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerSummary> findSummary(UUID id) {
        return customers.findById(id).map(CustomerService::toSummary);
    }

    // ---- Pembantu ----

    private Customer loadAccessible(UUID id) {
        return loadAccessible(id, currentUser.current());
    }

    /** Nasabah di cabang yang tidak boleh diakses dijawab "tidak ditemukan", bukan "dilarang". */
    private Customer loadAccessible(UUID id, CurrentUser user) {
        Customer customer = customers.findById(id).orElseThrow(() -> new NotFoundException("Nasabah", id));
        if (!user.canAccessBranch(customer.getBranchCode())) {
            throw new NotFoundException("Nasabah", id);
        }
        return customer;
    }

    private Customer.Profile toProfile(String fullName, String birthPlace, java.time.LocalDate birthDate,
                                       String phone, String email, String address, String city, String taxId,
                                       String occupation, String employerName, BigDecimal monthlyIncome) {
        return new Customer.Profile(
                fullName.trim(), blankToNull(birthPlace), birthDate, phone.trim(), blankToNull(email),
                address.trim(), city.trim(), toTaxId(taxId), blankToNull(occupation), blankToNull(employerName),
                monthlyIncome == null ? null : Money.of(monthlyIncome, Money.IDR));
    }

    private Customer.TaxIdData toTaxId(String taxId) {
        if (taxId == null || taxId.isBlank()) {
            return null;
        }
        String digits = taxId.replaceAll("[^0-9]", "");
        if (digits.length() != 15 && digits.length() != 16) {
            throw new BusinessException(CustomerErrorCode.INVALID_TAX_ID, "NPWP harus 15 atau 16 digit");
        }
        return new Customer.TaxIdData(cipher.encrypt(digits), last4(digits));
    }

    private static String last4(String digits) {
        return digits.substring(digits.length() - 4);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Menetralkan karakter khusus LIKE. Karakter escape yang dipakai di kueri adalah tanda seru. */
    private static String escapeLike(String value) {
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private static BigDecimal income(Customer customer) {
        return customer.getMonthlyIncome() == null ? null : customer.getMonthlyIncome().amount();
    }

    private static CustomerSummary toSummary(Customer c) {
        return new CustomerSummary(c.getId(), c.getCustomerNumber(), c.getFullName(), c.getBranchCode(),
                c.getKycStatus(), income(c));
    }

    private static CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getVersion(), c.getCustomerNumber(), PiiMasking.mask(c.getNationalIdLast4()),
                c.getFullName(), c.getBirthPlace(), c.getBirthDate(), c.getPhone(), c.getEmail(), c.getAddress(),
                c.getCity(), PiiMasking.mask(c.getTaxIdLast4()), c.getOccupation(), c.getEmployerName(), income(c),
                c.getBranchCode(), c.getKycStatus(), c.getKycDecidedAt(), c.getKycDecidedBy(), c.getKycNote(),
                c.getCreatedAt(), c.getCreatedBy(), c.getUpdatedAt(), c.getUpdatedBy());
    }
}