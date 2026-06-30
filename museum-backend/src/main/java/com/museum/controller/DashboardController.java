package com.museum.controller;

import com.museum.dto.ApiResponse;
import com.museum.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取仪表盘综合数据（GET，所有角色可用）
     * 包含：展厅概览视图、文物朝代分布、文物类别分布
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> getDashboard() {
        try {
            Map<String, Object> data = dashboardService.getDashboardData();
            return ApiResponse.success(data);
        } catch (Exception e) {
            return ApiResponse.error("获取仪表盘数据失败: " + e.getMessage());
        }
    }
}
