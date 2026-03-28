package com.shihui.rz.controller;

import com.shihui.rz.dto.AdditionLogForm;
import com.shihui.rz.dto.AdditionTaskForm;
import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.service.AdditionService;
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
@RequestMapping("/api/additions")
public class AdditionController {

    private final AdditionService additionService;

    public AdditionController(AdditionService additionService) {
        this.additionService = additionService;
    }

    @GetMapping("/tasks")
    public ApiResult<List<Map<String, Object>>> tasks() {
        return ApiResult.ok(additionService.taskRows());
    }

    @PostMapping("/tasks")
    public ApiResult<Void> createTask(@Valid @RequestBody AdditionTaskForm form) {
        additionService.saveTask(null, form);
        return ApiResult.okMsg("投加任务已创建");
    }

    @PutMapping("/tasks/{id}")
    public ApiResult<Void> updateTask(@PathVariable Long id, @Valid @RequestBody AdditionTaskForm form) {
        additionService.saveTask(id, form);
        return ApiResult.okMsg("投加任务已更新");
    }

    @DeleteMapping("/tasks/{id}")
    public ApiResult<Void> removeTask(@PathVariable Long id) {
        additionService.removeTask(id);
        return ApiResult.okMsg("投加任务已删除");
    }

    @GetMapping("/logs")
    public ApiResult<List<Map<String, Object>>> logs() {
        return ApiResult.ok(additionService.logRows());
    }

    @PostMapping("/logs")
    public ApiResult<Void> createLog(@Valid @RequestBody AdditionLogForm form) {
        additionService.saveLog(null, form);
        return ApiResult.okMsg("投加记录已保存");
    }

    @PutMapping("/logs/{id}")
    public ApiResult<Void> updateLog(@PathVariable Long id, @Valid @RequestBody AdditionLogForm form) {
        additionService.saveLog(id, form);
        return ApiResult.okMsg("投加记录已更新");
    }

    @DeleteMapping("/logs/{id}")
    public ApiResult<Void> removeLog(@PathVariable Long id) {
        additionService.removeLog(id);
        return ApiResult.okMsg("投加记录已删除");
    }
}

