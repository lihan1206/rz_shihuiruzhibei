package com.shihui.rz.controller;

import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.dto.TankForm;
import com.shihui.rz.service.TankService;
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
@RequestMapping("/api/tanks")
public class TankController {

    private final TankService tankService;

    public TankController(TankService tankService) {
        this.tankService = tankService;
    }

    @GetMapping
    public ApiResult<List<Map<String, Object>>> list() {
        return ApiResult.ok(tankService.all());
    }

    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody TankForm form) {
        tankService.save(null, form);
        return ApiResult.okMsg("储罐信息已创建");
    }

    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody TankForm form) {
        tankService.save(id, form);
        return ApiResult.okMsg("储罐状态已更新");
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> remove(@PathVariable Long id) {
        tankService.remove(id);
        return ApiResult.okMsg("储罐信息已删除");
    }
}

