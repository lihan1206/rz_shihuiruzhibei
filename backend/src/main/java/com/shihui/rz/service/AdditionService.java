package com.shihui.rz.service;

import com.shihui.rz.dto.AdditionLogForm;
import com.shihui.rz.dto.AdditionTaskForm;

import java.util.List;
import java.util.Map;

public interface AdditionService {
    List<Map<String, Object>> taskRows();

    List<Map<String, Object>> logRows();

    void saveTask(Long id, AdditionTaskForm form);

    void saveLog(Long id, AdditionLogForm form);

    void removeTask(Long id);

    void removeLog(Long id);
}

