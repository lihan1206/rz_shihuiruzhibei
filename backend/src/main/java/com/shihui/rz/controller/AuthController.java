package com.shihui.rz.controller;

import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.dto.LoginCmd;
import com.shihui.rz.dto.LoginView;
import com.shihui.rz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResult<LoginView> login(@Valid @RequestBody LoginCmd cmd) {
        return ApiResult.ok("登录成功", authService.login(cmd));
    }

    @GetMapping("/me")
    public ApiResult<Map<String, Object>> me() {
        return ApiResult.ok(authService.me());
    }
}

