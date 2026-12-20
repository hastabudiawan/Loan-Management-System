package com.lms.identity.domain;

import com.lms.common.audit.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(schema = "identity", name = "app_user")
public class AppUser extends BaseEntity {

    @Column(name = "keycloak_subject", nullable = false, updatable = false, length = 64)
    private String keycloakSubject;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "all_branches", nullable = false)
    private boolean allBranches;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(schema = "identity", name = "user_branch", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "branch_code", nullable = false, length = 20)
    private Set<String> branchCodes = new HashSet<>();

    protected AppUser() {
    }

    public static AppUser provision(String keycloakSubject, String username, String displayName, String email) {
        AppUser user = new AppUser();
        user.keycloakSubject = keycloakSubject;
        user.username = username;
        user.displayName = displayName;
        user.email = email;
        return user;
    }

    /** Mengganti seluruh cakupan akses cabang. */
    public void changeAccess(boolean allBranches, Set<String> branchCodes) {
        this.allBranches = allBranches;
        this.branchCodes.clear();
        this.branchCodes.addAll(branchCodes);
    }

    public String getKeycloakSubject() {
        return keycloakSubject;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAllBranches() {
        return allBranches;
    }

    public Set<String> getBranchCodes() {
        return Collections.unmodifiableSet(branchCodes);
    }
}