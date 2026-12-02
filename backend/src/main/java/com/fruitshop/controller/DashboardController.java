package com.fruitshop.controller;

import com.fruitshop.dto.AdminDashboardResponse;
import com.fruitshop.dto.UserDashboardResponse;
import com.fruitshop.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/admin/dashboard")
    public AdminDashboardResponse admin() {
        return dashboardService.adminDashboard();
    }

    @GetMapping("/api/user/dashboard")
    public UserDashboardResponse user() {
        return dashboardService.userDashboard();
    }
}
