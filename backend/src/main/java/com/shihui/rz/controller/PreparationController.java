package com.shihui.rz.controller;

import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.dto.PreparationLogForm;
import com.shihui.rz.dto.PreparationTaskForm;
import com.shihui.rz.service.PreparationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/preparations")
public class PreparationController {

    private final PreparationService preparationService;

    public PreparationController(PreparationService preparationService) {
        this.preparationService = preparationService;
    }

    @GetMapping("/tasks")
    public ApiResult<List<Map<String, Object>>> tasks() {
        return ApiResult.ok(preparationService.taskRows());
    }

    @PostMapping("/tasks")
    public ApiResult<Void> createTask(@Valid @RequestBody PreparationTaskForm form) {
        preparationService.saveTask(null, form);
        return ApiResult.okMsg("制备任务已创建");
    }

    @PutMapping("/tasks/{id}")
    public ApiResult<Void> updateTask(@PathVariable Long id, @Valid @RequestBody PreparationTaskForm form) {
        preparationService.saveTask(id, form);
        return ApiResult.okMsg("制备任务已更新");
    }

    @DeleteMapping("/tasks/{id}")
    public ApiResult<Void> removeTask(@PathVariable Long id) {
        preparationService.removeTask(id);
        return ApiResult.okMsg("制备任务已删除");
    }

    @GetMapping("/logs")
    public ApiResult<List<Map<String, Object>>> logs() {
        return ApiResult.ok(preparationService.logRows());
    }

    @PostMapping("/logs")
    public ApiResult<Void> createLog(@Valid @RequestBody PreparationLogForm form) {
        preparationService.saveLog(null, form);
        return ApiResult.okMsg("制备记录已保存");
    }

    @PutMapping("/logs/{id}")
    public ApiResult<Void> updateLog(@PathVariable Long id, @Valid @RequestBody PreparationLogForm form) {
        preparationService.saveLog(id, form);
        return ApiResult.okMsg("制备记录已更新");
    }

    @DeleteMapping("/logs/{id}")
    public ApiResult<Void> removeLog(@PathVariable Long id) {
        preparationService.removeLog(id);
        return ApiResult.okMsg("制备记录已删除");
    }
}

