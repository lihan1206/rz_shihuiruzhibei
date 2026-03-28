package com.shihui.rz.service;

import com.shihui.rz.dto.MaterialForm;

import java.util.List;
import java.util.Map;

public interface MaterialService {
    List<Map<String, Object>> all();

    void create(MaterialForm form);

    void update(Long id, MaterialForm form);

    void remove(Long id);
}

