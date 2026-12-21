package com.lms.masterdata.domain;

import com.lms.common.audit.BaseEntity;
import com.lms.common.money.Money;
import com.lms.common.money.MoneyAttributeConverter;
import com.lms.masterdata.api.InterestMethod;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(schema = "master_data", name = "product")
public class Product extends BaseEntity {

    @Column(name = "code", nullable = false, updatable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "interest_method", nullable = false, length = 30)
    private InterestMethod interestMethod;

    @Column(name = "annual_interest_rate", nullable = false, precision = 9, scale = 6)
    private BigDecimal annualInterestRate;

    @Convert(converter = MoneyAttributeConverter.class)
    @Column(name = "min_amount", nullable = false, precision = 19, scale = 2)
    private Money minAmount;

    @Convert(converter = MoneyAttributeConverter.class)
    @Column(name = "max_amount", nullable = false, precision = 19, scale = 2)
    private Money maxAmount;

    @Column(name = "min_tenor_months", nullable = false)
    private int minTenorMonths;

    @Column(name = "max_tenor_months", nullable = false)
    private int maxTenorMonths;

    @Column(name = "admin_fee_percent", nullable = false, precision = 9, scale = 6)
    private BigDecimal adminFeePercent;

    @Convert(converter = MoneyAttributeConverter.class)
    @Column(name = "fixed_fee", nullable = false, precision = 19, scale = 2)
    private Money fixedFee;

    @Column(name = "penalty_rate_per_day", nullable = false, precision = 9, scale = 6)
    private BigDecimal penaltyRatePerDay;

    @Column(name = "grace_days", nullable = false)
    private int graceDays;

    @Column(name = "collateral_required", nullable = false)
    private boolean collateralRequired;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected Product() {
    }

    public static Product create(String code, ProductTerms terms) {
        Product product = new Product();
        product.code = code;
        product.revise(terms);
        return product;
    }

    /** Mengganti seluruh ketentuan produk. Kode produk tidak dapat diubah. */
    public void revise(ProductTerms terms) {
        this.name = terms.name();
        this.description = terms.description();
        this.interestMethod = terms.interestMethod();
        this.annualInterestRate = terms.annualInterestRate();
        this.minAmount = terms.minAmount();
        this.maxAmount = terms.maxAmount();
        this.minTenorMonths = terms.minTenorMonths();
        this.maxTenorMonths = terms.maxTenorMonths();
        this.adminFeePercent = terms.adminFeePercent();
        this.fixedFee = terms.fixedFee();
        this.penaltyRatePerDay = terms.penaltyRatePerDay();
        this.graceDays = terms.graceDays();
        this.collateralRequired = terms.collateralRequired();
        this.active = terms.active();
    }

    public ProductTerms terms() {
        return new ProductTerms(name, description, interestMethod, annualInterestRate, minAmount, maxAmount,
                minTenorMonths, maxTenorMonths, adminFeePercent, fixedFee, penaltyRatePerDay, graceDays,
                collateralRequired, active);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public InterestMethod getInterestMethod() {
        return interestMethod;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public Money getMinAmount() {
        return minAmount;
    }

    public Money getMaxAmount() {
        return maxAmount;
    }

    public int getMinTenorMonths() {
        return minTenorMonths;
    }

    public int getMaxTenorMonths() {
        return maxTenorMonths;
    }

    public BigDecimal getAdminFeePercent() {
        return adminFeePercent;
    }

    public Money getFixedFee() {
        return fixedFee;
    }

    public BigDecimal getPenaltyRatePerDay() {
        return penaltyRatePerDay;
    }

    public int getGraceDays() {
        return graceDays;
    }

    public boolean isCollateralRequired() {
        return collateralRequired;
    }

    public boolean isActive() {
        return active;
    }
}