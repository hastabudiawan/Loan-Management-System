package com.lms.customer.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.lms.common.crypto.BlindIndex;
import com.lms.common.crypto.FieldCipher;
import com.lms.common.error.BusinessException;
import com.lms.common.error.NotFoundException;
import com.lms.common.time.TimeConfig;
import com.lms.common.web.PageResponse;
import com.lms.customer.api.CreateCustomerRequest;
import com.lms.customer.api.CustomerErrorCode;
import com.lms.customer.api.CustomerResponse;
import com.lms.customer.api.CustomerSummary;
import com.lms.customer.api.UpdateCustomerRequest;
import com.lms.customer.domain.Customer;
import com.lms.customer.domain.CustomerRepository;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.api.CurrentUser;
import com.lms.identity.api.CurrentUserProvider;
import com.lms.identity.api.LmsRole;
import com.lms.masterdata.api.BranchCatalog;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final String NIK = "3171234567890001";

    @Mock
    private CustomerRepository customers;
    @Mock
    private CurrentUserProvider currentUser;
    @Mock
    private BranchCatalog branches;
    @Mock
    private AuditTrail auditTrail;

    private final FieldCipher cipher = new FieldCipher(key(1));
    private final BlindIndex blindIndex = new BlindIndex(key(2));
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-20T03:00:00Z"), TimeConfig.BUSINESS_ZONE);

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(customers, cipher, blindIndex, currentUser, branches, auditTrail, clock);
    }

    private static byte[] key(int fill) {
        byte[] key = new byte[32];
        Arrays.fill(key, (byte) fill);
        return key;
    }

    private static CurrentUser userWithBranches(String... branchCodes) {
        return new CurrentUser(UUID.randomUUID(), "sub-1", "analis.dev", "Analis", Set.of(LmsRole.ANALYST),
                false, Set.of(branchCodes));
    }

    private static CurrentUser userWithAllBranches() {
        return new CurrentUser(UUID.randomUUID(), "sub-2", "admin.dev", "Admin", Set.of(LmsRole.ADMIN),
                true, Set.of());
    }

    private static CreateCustomerRequest createRequest(String nationalId, String branchCode) {
        return new CreateCustomerRequest(nationalId, "Budi Santoso", "Jakarta", LocalDate.of(1990, 5, 17),
                "081234567890", "budi@example.com", "Jl. Merdeka 1", "Jakarta", "01.234.567.8-901.000",
                "Karyawan", "PT Contoh", new BigDecimal("12500000"), branchCode);
    }

    private Customer existingCustomer(String branchCode) {
        Customer customer = Customer.register("C00000001", branchCode,
                new Customer.NationalIdData(cipher.encrypt(NIK), blindIndex.hash(NIK), "0001"),
                new Customer.Profile("Budi Santoso", "Jakarta", LocalDate.of(1990, 5, 17), "081234567890", null,
                        "Jl. Merdeka 1", "Jakarta", null, null, null, null));
        ReflectionTestUtils.setField(customer, "id", UUID.randomUUID());
        return customer;
    }

    @Test
    void pendaftaranMenyimpanNikTerenkripsiDanHashBukanTeksAsli() {
        when(currentUser.current()).thenReturn(userWithBranches("JKT01"));
        when(branches.isActive("JKT01")).thenReturn(true);
        when(customers.existsByNationalIdHash(anyString())).thenReturn(false);
        when(customers.nextCustomerNumber()).thenReturn(42L);
        when(customers.saveAndFlush(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());
            return saved;
        });

        CustomerResponse response = service.register(createRequest(NIK, "jkt01"));

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customers).saveAndFlush(captor.capture());
        Customer saved = captor.getValue();
        assertThat(saved.getNationalIdEncrypted()).startsWith("v1:").doesNotContain(NIK);
        assertThat(cipher.decrypt(saved.getNationalIdEncrypted())).isEqualTo(NIK);
        assertThat(saved.getNationalIdHash()).isEqualTo(blindIndex.hash(NIK));
        assertThat(saved.getNationalIdLast4()).isEqualTo("0001");
        assertThat(saved.getCustomerNumber()).isEqualTo("C00000042");
        assertThat(saved.getBranchCode()).isEqualTo("JKT01");
        assertThat(response.nationalIdMasked()).isEqualTo("************0001");
        assertThat(response.taxIdMasked()).isEqualTo("************1000");
        verify(auditTrail).record(eq("CUSTOMER_REGISTERED"), eq("Customer"), anyString(), anyString());
    }

    @Test
    void pendaftaranDitolakBilaCabangDiLuarAksesPengguna() {
        when(currentUser.current()).thenReturn(userWithBranches("JKT01"));

        assertThatThrownBy(() -> service.register(createRequest(NIK, "BDG01")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(CustomerErrorCode.BRANCH_NOT_ALLOWED);
        verify(customers, never()).saveAndFlush(any());
    }

    @Test
    void pendaftaranDitolakBilaCabangTidakAktif() {
        when(currentUser.current()).thenReturn(userWithAllBranches());
        when(branches.isActive("XXX99")).thenReturn(false);

        assertThatThrownBy(() -> service.register(createRequest(NIK, "XXX99")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(CustomerErrorCode.BRANCH_INVALID);
    }

    @Test
    void pendaftaranDitolakBilaNikSudahTerdaftar() {
        when(currentUser.current()).thenReturn(userWithAllBranches());
        when(branches.isActive("JKT01")).thenReturn(true);
        when(customers.existsByNationalIdHash(blindIndex.hash(NIK))).thenReturn(true);

        assertThatThrownBy(() -> service.register(createRequest(NIK, "JKT01")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(CustomerErrorCode.DUPLICATE_NATIONAL_ID);
        verify(customers, never()).saveAndFlush(any());
    }

    @Test
    void nasabahDiCabangLainDianggapTidakDitemukan() {
        Customer customer = existingCustomer("BDG01");
        when(currentUser.current()).thenReturn(userWithBranches("JKT01"));
        when(customers.findById(customer.getId())).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> service.get(customer.getId())).isInstanceOf(NotFoundException.class);
    }

    @Test
    void penggunaTanpaCabangMendapatDaftarKosongTanpaMenyentuhDatabase() {
        when(currentUser.current()).thenReturn(userWithBranches());

        PageResponse<CustomerSummary> result = service.search("budi", 0, 20);

        assertThat(result.items()).isEmpty();
        assertThat(result.totalItems()).isZero();
        verifyNoInteractions(customers);
    }

    @Test
    void pembaruanDenganVersiBasiDitolak() {
        Customer customer = existingCustomer("JKT01");
        ReflectionTestUtils.setField(customer, "version", 3L);
        when(currentUser.current()).thenReturn(userWithBranches("JKT01"));
        when(customers.findById(customer.getId())).thenReturn(Optional.of(customer));
        UpdateCustomerRequest request = new UpdateCustomerRequest(2L, "Budi Santoso", "Jakarta",
                LocalDate.of(1990, 5, 17), "081234567890", null, "Jl. Merdeka 1", "Jakarta", null, null, null, null);

        assertThatThrownBy(() -> service.update(customer.getId(), request))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
        verify(customers, never()).saveAndFlush(any());
    }

    @Test
    void melihatNikLengkapMencatatAuditDanMengembalikanTeksAsli() {
        Customer customer = existingCustomer("JKT01");
        when(currentUser.current()).thenReturn(userWithBranches("JKT01"));
        when(customers.findById(customer.getId())).thenReturn(Optional.of(customer));

        String nationalId = service.revealNationalId(customer.getId()).nationalId();

        assertThat(nationalId).isEqualTo(NIK);
        verify(auditTrail).record(eq("CUSTOMER_NATIONAL_ID_VIEWED"), eq("Customer"),
                eq(customer.getId().toString()), anyString());
    }
}