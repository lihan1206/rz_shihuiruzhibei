package com.shihui.rz.service;

import com.shihui.rz.dto.PreparationLogForm;
import com.shihui.rz.dto.PreparationTaskForm;

import java.util.List;
import java.util.Map;

public interface PreparationService {
    List<Map<String, Object>> taskRows();

    List<Map<String, Object>> logRows();

    void saveTask(Long id, PreparationTaskForm form);

    void saveLog(Long id, PreparationLogForm form);

    void removeTask(Long id);

    void removeLog(Long id);
}

