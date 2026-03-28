package com.shihui.rz.service;

import com.shihui.rz.dto.LoginCmd;
import com.shihui.rz.dto.LoginView;

import java.util.Map;

public interface AuthService {
    LoginView login(LoginCmd cmd);

    Map<String, Object> me();
}

