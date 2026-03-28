package com.shihui.rz.security;

import com.shihui.rz.entity.UserAccount;
import com.shihui.rz.exception.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityHelper {

    public UserAccount currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginPrincipal principal)) {
            throw new BizException("登录状态已失效，请重新登录");
        }
        return principal.getUser();
    }
}

