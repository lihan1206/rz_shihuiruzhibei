package com.shihui.rz.dto;

import com.shihui.rz.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserForm(
        @NotBlank(message = "请输入账号")
        String username,
        @Size(min = 6, max = 20, message = "密码长度为6到20位")
        String password,
        @NotBlank(message = "请输入姓名")
        String displayName,
        @NotNull(message = "请选择角色")
        UserRole role,
        @NotNull(message = "请选择状态")
        Boolean enabled
) {
}

