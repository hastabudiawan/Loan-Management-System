package com.lms.masterdata.application;

import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.error.NotFoundException;
import com.lms.common.money.Money;
import com.lms.identity.api.AuditTrail;
import com.lms.masterdata.api.BranchCatalog;
import com.lms.masterdata.api.BranchRequest;
import com.lms.masterdata.api.BranchView;
import com.lms.masterdata.api.MasterDataErrorCode;
import com.lms.masterdata.api.ProductCatalog;
import com.lms.masterdata.api.ProductRequest;
import com.lms.masterdata.api.ProductView;
import com.lms.masterdata.domain.Branch;
import com.lms.masterdata.domain.BranchRepository;
import com.lms.masterdata.domain.Product;
import com.lms.masterdata.domain.ProductRepository;
import com.lms.masterdata.domain.ProductTerms;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MasterDataService implements BranchCatalog, ProductCatalog {

    private final BranchRepository branches;
    private final ProductRepository products;
    private final AuditTrail auditTrail;

    public MasterDataService(BranchRepository branches, ProductRepository products, AuditTrail auditTrail) {
        this.branches = branches;
        this.products = products;
        this.auditTrail = auditTrail;
    }

    // ---- Cabang ----

    @Transactional(readOnly = true)
    public List<BranchView> listBranches(boolean includeInactive) {
        List<Branch> result = includeInactive
                ? branches.findAllByOrderByCodeAsc()
                : branches.findAllByActiveTrueOrderByCodeAsc();
        return result.stream().map(MasterDataService::toView).toList();
    }

    @Transactional
    public BranchView createBranch(BranchRequest request) {
        String code = requireCode(request.code(), "cabang");
        if (branches.existsByCode(code)) {
            throw new BusinessException(MasterDataErrorCode.DUPLICATE_CODE, "Kode cabang sudah dipakai: " + code);
        }
        Branch branch = Branch.create(code, request.name(), request.address(), request.city(),
                request.active() == null || request.active());
        branches.saveAndFlush(branch);
        auditTrail.record("BRANCH_CREATED", "Branch", String.valueOf(branch.getId()),
                "code=" + code + ", aktif=" + branch.isActive());
        return toView(branch);
    }

    @Transactional
    public BranchView updateBranch(String code, BranchRequest request) {
        Branch branch = branches.findByCode(code).orElseThrow(() -> new NotFoundException("Cabang", code));
        if (request.code() != null && !request.code().equals(branch.getCode())) {
            throw new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, "Kode cabang tidak dapat diubah");
        }
        branch.requireVersion(request.version());
        boolean wasActive = branch.isActive();
        branch.revise(request.name(), request.address(), request.city(),
                request.active() == null ? branch.isActive() : request.active());
        branches.saveAndFlush(branch);
        auditTrail.record("BRANCH_UPDATED", "Branch", String.valueOf(branch.getId()),
                "code=" + code + ", aktif: " + wasActive + " -> " + branch.isActive());
        return toView(branch);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(String branchCode) {
        return branchCode != null && branches.findByCode(branchCode).map(Branch::isActive).orElse(false);
    }

    // ---- Produk ----

    @Transactional(readOnly = true)
    public List<ProductView> listProducts(boolean includeInactive) {
        List<Product> result = includeInactive
                ? products.findAllByOrderByCodeAsc()
                : products.findAllByActiveTrueOrderByCodeAsc();
        return result.stream().map(MasterDataService::toView).toList();
    }

    @Transactional(readOnly = true)
    public ProductView getProduct(UUID id) {
        return products.findById(id).map(MasterDataService::toView)
                .orElseThrow(() -> new NotFoundException("Produk", id));
    }

    @Transactional
    public ProductView createProduct(ProductRequest request) {
        String code = requireCode(request.code(), "produk");
        if (products.existsByCode(code)) {
            throw new BusinessException(MasterDataErrorCode.DUPLICATE_CODE, "Kode produk sudah dipakai: " + code);
        }
        ProductTerms terms = toTerms(request);
        Product product = Product.create(code, terms);
        products.saveAndFlush(product);
        auditTrail.record("PRODUCT_CREATED", "Product", String.valueOf(product.getId()),
                "code=" + code + "; " + terms.summary());
        return toView(product);
    }

    @Transactional
    public ProductView updateProduct(UUID id, ProductRequest request) {
        Product product = products.findById(id).orElseThrow(() -> new NotFoundException("Produk", id));
        if (request.code() != null && !request.code().equals(product.getCode())) {
            throw new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, "Kode produk tidak dapat diubah");
        }
        product.requireVersion(request.version());
        String before = product.terms().summary();
        ProductTerms terms = toTerms(request);
        product.revise(terms);
        products.saveAndFlush(product);
        auditTrail.record("PRODUCT_UPDATED", "Product", id.toString(),
                "code=" + product.getCode() + "; sebelum: " + before + "; sesudah: " + terms.summary());
        return toView(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductView> findActiveById(UUID id) {
        return products.findById(id).filter(Product::isActive).map(MasterDataService::toView);
    }

    // ---- Pemetaan ----

    private static String requireCode(String code, String label) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, "Kode " + label + " wajib diisi");
        }
        return code.trim();
    }

    private static ProductTerms toTerms(ProductRequest r) {
        return new ProductTerms(
                r.name(), r.description(), r.interestMethod(), r.annualInterestRate(),
                Money.of(r.minAmount(), Money.IDR), Money.of(r.maxAmount(), Money.IDR),
                r.minTenorMonths(), r.maxTenorMonths(),
                orZero(r.adminFeePercent()), Money.of(orZero(r.fixedFee()), Money.IDR), orZero(r.penaltyRatePerDay()),
                r.graceDays() == null ? 0 : r.graceDays(),
                r.collateralRequired() != null && r.collateralRequired(),
                r.active() == null || r.active());
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static BranchView toView(Branch b) {
        return new BranchView(b.getId(), b.getVersion(), b.getCode(), b.getName(), b.getAddress(), b.getCity(),
                b.isActive());
    }

    private static ProductView toView(Product p) {
        return new ProductView(p.getId(), p.getVersion(), p.getCode(), p.getName(), p.getDescription(),
                p.getInterestMethod(), p.getAnnualInterestRate(),
                p.getMinAmount().amount(), p.getMaxAmount().amount(),
                p.getMinTenorMonths(), p.getMaxTenorMonths(),
                p.getAdminFeePercent(), p.getFixedFee().amount(), p.getPenaltyRatePerDay(),
                p.getGraceDays(), p.isCollateralRequired(), p.isActive());
    }
}