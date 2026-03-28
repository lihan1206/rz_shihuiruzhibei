package com.shihui.rz.service;

import com.shihui.rz.dto.TankForm;

import java.util.List;
import java.util.Map;

public interface TankService {
    List<Map<String, Object>> all();

    void save(Long id, TankForm form);

    void remove(Long id);
}

