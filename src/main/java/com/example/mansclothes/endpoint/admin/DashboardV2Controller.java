package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.DashboardService;
import com.example.mansclothes.dto.ResultResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v2/dashboard")
@RequiredArgsConstructor
@CrossOrigin
public class DashboardV2Controller {
    private final DashboardService dashboardService;

    @GetMapping("/users/count")
    public ResultResponse<Long> countUsersByRole() {
        return dashboardService.countUsersByRole();
    }

    @GetMapping("/top-products")
    public ResultResponse<List<Map<String, Object>>> getTop5Products() {
        return dashboardService.getTop5ProductsByCompletedOrders();
    }

    @GetMapping("/profits-product")
    public ResponseEntity<ResultResponse<List<Map<String, Object>>>> getProfitByProduct(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Gọi service để lấy dữ liệu phân trang
        ResultResponse<List<Map<String, Object>>> response = dashboardService.getProfitByProduct(page, size);

        // Trả về dữ liệu phân trang
        return ResponseEntity.ok(response);
    }


    @GetMapping("/orders/completed/count")
    public ResultResponse<Long> countCompletedOrders() {
        return dashboardService.countCompletedOrders();
    }

    @GetMapping("/revenue/daily")
    public ResultResponse<Integer> getDailyRevenue() {
        return dashboardService.getDailyRevenue();
    }

    @GetMapping("/revenue/monthly")
    public ResultResponse<Integer> getMonthlyRevenue() {
        return dashboardService.getMonthlyRevenue();
    }

    @GetMapping("/revenue/yearly")
    public ResultResponse<Integer> getYearlyRevenue() {
        return dashboardService.getYearlyRevenue();
    }

    @GetMapping("/products/quan/not-deleted")
    public ResultResponse<Long> getTotalQuanNotDeleted() {
        return dashboardService.getTotalQuanNotDeleted();
    }

    @GetMapping("/products/quan/deleted")
    public ResultResponse<Long> getTotalQuanDeleted() {
        return dashboardService.getTotalQuanDeleted();
    }

    @GetMapping("/products/ao/not-deleted")
    public ResultResponse<Long> getTotalAoNotDeleted() {
        return dashboardService.getTotalAoNotDeleted();
    }

    @GetMapping("/products/ao/deleted")
    public ResultResponse<Long> getTotalAoDeleted() {
        return dashboardService.getTotalAoDeleted();
    }

    @GetMapping("/products/quan")
    public ResultResponse<Long> getTotalQuan() {
        return dashboardService.getTotalQuan();
    }

    @GetMapping("/products/ao")
    public ResultResponse<Long> getTotalAo() {
        return dashboardService.getTotalAo();
    }

    @GetMapping("/list-daily-revenue")
    public ResponseEntity<ResultResponse<List<Map<String, Object>>>> findListDailyRevenue(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        // Chuyển LocalDate sang LocalDateTime
        LocalDateTime startDateTime = startDate.atStartOfDay(); // Thêm 00:00:00
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59); // Thêm 23:59:59

        // Gọi service với LocalDateTime
        ResultResponse<List<Map<String, Object>>> response = dashboardService.findListDailyRevenueByDateRange(startDateTime, endDateTime);
        return ResponseEntity.ok(response);
    }


}
