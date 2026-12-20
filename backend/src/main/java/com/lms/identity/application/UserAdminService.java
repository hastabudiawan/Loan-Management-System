package com.lms.identity.application;

import com.lms.common.error.NotFoundException;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.api.UserView;
import com.lms.identity.domain.AppUser;
import com.lms.identity.domain.AppUserRepository;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdminService {

    private final AppUserRepository users;
    private final AuditTrail auditTrail;

    public UserAdminService(AppUserRepository users, AuditTrail auditTrail) {
        this.users = users;
        this.auditTrail = auditTrail;
    }

    @Transactional(readOnly = true)
    public List<UserView> listUsers() {
        return users.findAllByOrderByUsernameAsc().stream().map(UserAdminService::toView).toList();
    }

    @Transactional
    public UserView updateAccess(UUID id, boolean allBranches, Set<String> branchCodes) {
        AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("Pengguna", id));
        Set<String> normalized = normalize(branchCodes);

        String before = describe(user.isAllBranches(), user.getBranchCodes());
        user.changeAccess(allBranches, normalized);
        String after = describe(allBranches, normalized);

        auditTrail.record("USER_ACCESS_CHANGED", "AppUser", id.toString(),
                "username=" + user.getUsername() + "; sebelum: " + before + "; sesudah: " + after);
        return toView(user);
    }

    private static Set<String> normalize(Set<String> codes) {
        Set<String> result = new TreeSet<>();
        for (String code : codes) {
            String trimmed = code.trim().toUpperCase();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    private static String describe(boolean allBranches, Set<String> branchCodes) {
        return "allBranches=" + allBranches + ", cabang=" + new TreeSet<>(branchCodes);
    }

    private static UserView toView(AppUser user) {
        return new UserView(user.getId(), user.getUsername(), user.getDisplayName(), user.getEmail(),
                user.isActive(), user.isAllBranches(), new TreeSet<>(user.getBranchCodes()));
    }
}