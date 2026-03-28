package com.shihui.rz.service.impl;

import com.shihui.rz.dto.LoginCmd;
import com.shihui.rz.dto.LoginView;
import com.shihui.rz.security.JwtTokenService;
import com.shihui.rz.security.LoginPrincipal;
import com.shihui.rz.security.SecurityHelper;
import com.shihui.rz.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final JwtTokenService tokenService;
    private final SecurityHelper securityHelper;

    public AuthServiceImpl(AuthenticationManager authManager,
                           JwtTokenService tokenService,
                           SecurityHelper securityHelper) {
        this.authManager = authManager;
        this.tokenService = tokenService;
        this.securityHelper = securityHelper;
    }

    @Override
    public LoginView login(LoginCmd cmd) {
        LoginPrincipal principal = (LoginPrincipal) authManager.authenticate(
                new UsernamePasswordAuthenticationToken(cmd.username(), cmd.password())
        ).getPrincipal();
        return new LoginView(
                tokenService.createToken(principal),
                principal.getUsername(),
                principal.getUser().getRole().name(),
                principal.getUser().getDisplayName()
        );
    }

    @Override
    public Map<String, Object> me() {
        var user = securityHelper.currentUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("displayName", user.getDisplayName());
        data.put("role", user.getRole().name());
        return data;
    }
}

