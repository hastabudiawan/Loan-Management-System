package com.lms.masterdata.domain;

import com.lms.common.audit.BaseEntity;
import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(schema = "master_data", name = "branch")
public class Branch extends BaseEntity {

    @Column(name = "code", nullable = false, updatable = false, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected Branch() {
    }

    public static Branch create(String code, String name, String address, String city, boolean active) {
        Branch branch = new Branch();
        branch.code = code;
        branch.revise(name, address, city, active);
        return branch;
    }

    public void revise(String name, String address, String city, boolean active) {
        if (name == null || name.isBlank()) {
            throw new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, "Nama cabang wajib diisi");
        }
        this.name = name.trim();
        this.address = blankToNull(address);
        this.city = blankToNull(city);
        this.active = active;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public boolean isActive() {
        return active;
    }
}