package com.shihui.rz.controller;

import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.dto.UserForm;
import com.shihui.rz.service.UserAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserAdminService userAdminService;

    public UserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    public ApiResult<List<Map<String, Object>>> list() {
        return ApiResult.ok(userAdminService.all());
    }

    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody UserForm form) {
        userAdminService.save(null, form);
        return ApiResult.okMsg("用户已创建");
    }

    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        userAdminService.save(id, form);
        return ApiResult.okMsg("用户信息已更新");
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> remove(@PathVariable Long id) {
        userAdminService.remove(id);
        return ApiResult.okMsg("用户已删除");
    }
}
