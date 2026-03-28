package com.shihui.rz.service.impl;

import com.shihui.rz.dto.UserForm;
import com.shihui.rz.entity.UserAccount;
import com.shihui.rz.exception.BizException;
import com.shihui.rz.repository.UserAccountRepository;
import com.shihui.rz.security.SecurityHelper;
import com.shihui.rz.service.UserAdminService;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserAdminServiceImpl implements UserAdminService {

    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final SecurityHelper securityHelper;

    public UserAdminServiceImpl(UserAccountRepository userRepo,
                                PasswordEncoder passwordEncoder,
                                SecurityHelper securityHelper) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.securityHelper = securityHelper;
    }

    @Override
    public List<Map<String, Object>> all() {
        return userRepo.findAll(Sort.by(Sort.Direction.ASC, "createdAt")).stream()
                .map(this::toMap)
                .toList();
    }

    @Override
    public void save(Long id, UserForm form) {
        UserAccount user = id == null ? new UserAccount() : userRepo.findById(id)
                .orElseThrow(() -> new BizException("用户不存在"));
        if ((id == null || !user.getUsername().equals(form.username())) && userRepo.existsByUsername(form.username())) {
            throw new BizException("账号已存在，请更换后再试");
        }
        user.setUsername(form.username());
        user.setDisplayName(form.displayName());
        user.setRole(form.role());
        user.setEnabled(form.enabled());
        if (id == null) {
            if (form.password() == null || form.password().isBlank()) {
                throw new BizException("新建用户时必须填写密码");
            }
            user.setPasswordHash(passwordEncoder.encode(form.password()));
        } else if (form.password() != null && !form.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(form.password()));
        }
        userRepo.save(user);
    }

    @Override
    public void remove(Long id) {
        UserAccount user = userRepo.findById(id).orElseThrow(() -> new BizException("用户不存在"));
        if (securityHelper.currentUser().getId().equals(id)) {
            throw new BizException("当前登录账号不能删除自己");
        }
        userRepo.delete(user);
    }

    private Map<String, Object> toMap(UserAccount user) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", user.getId());
        row.put("username", user.getUsername());
        row.put("displayName", user.getDisplayName());
        row.put("role", user.getRole().name());
        row.put("enabled", user.getEnabled());
        row.put("createdAt", user.getCreatedAt());
        return row;
    }
}
