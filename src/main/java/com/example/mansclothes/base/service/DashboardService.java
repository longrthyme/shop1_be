package com.example.mansclothes.base.service;

import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.dto.ResultResponse;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface DashboardService {

    ResultResponse<Long> countUsersByRole();

    ResultResponse<List<Map<String, Object>>> getTop5ProductsByCompletedOrders();

    ResultResponse<Long> countCompletedOrders();

    ResultResponse<Integer> getDailyRevenue();

    ResultResponse<Integer> getMonthlyRevenue();

    ResultResponse<Integer> getYearlyRevenue();

    ResultResponse<Long> getTotalQuanNotDeleted();

    ResultResponse<Long> getTotalQuanDeleted();

    ResultResponse<Long> getTotalAoNotDeleted();

    ResultResponse<Long> getTotalAoDeleted();

    ResultResponse<Long> getTotalQuan();

    ResultResponse<Long> getTotalAo();

    ResultResponse<List<Map<String, Object>>> findListDailyRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    ResultResponse<List<Map<String, Object>>> getProfitByProduct(int page, int size);


}
