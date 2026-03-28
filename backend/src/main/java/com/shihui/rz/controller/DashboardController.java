package com.shihui.rz.controller;

import com.shihui.rz.dto.ApiResult;
import com.shihui.rz.dto.DashboardView;
import com.shihui.rz.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ApiResult<DashboardView> overview() {
        return ApiResult.ok(dashboardService.overview());
    }
}

