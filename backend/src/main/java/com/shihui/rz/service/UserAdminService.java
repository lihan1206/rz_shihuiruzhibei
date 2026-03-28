package com.shihui.rz.service;

import com.shihui.rz.dto.UserForm;

import java.util.List;
import java.util.Map;

public interface UserAdminService {
    List<Map<String, Object>> all();

    void save(Long id, UserForm form);

    void remove(Long id);
}

