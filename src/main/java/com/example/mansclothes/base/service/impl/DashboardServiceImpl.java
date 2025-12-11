package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.repo.*;
import com.example.mansclothes.base.service.DashboardService;
import com.example.mansclothes.dto.ResultResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.example.mansclothes.base.entity.OrderDetail;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final UserRepo userRepo;
    private final ProductRepo productRepo;
    private final OrderRepo orderRepo;
    private final ProductDetailRepo productDetailRepo;
    private final ProductDetailHistoryRepo historyRepo;

    @Override
    public ResultResponse<Long> countUsersByRole() {
        Long userCount = userRepo.countAlUsers();
        return new ResultResponse<>(userCount, 0L);
    }

    @Override
    public ResultResponse<List<Map<String, Object>>> getTop5ProductsByCompletedOrders() {
        // Sử dụng Sort để sắp xếp theo totalQuantity giảm dần
        Sort sort = Sort.by(Sort.Direction.DESC, "totalQuantity");

        // Tạo Pageable với kích thước 5 và sử dụng Sort
        Pageable top5 = PageRequest.of(0, 5, sort);

        // Gọi query từ repository
        Page<Object[]> results = productRepo.findTop5ProductsByCompletedOrders(top5);

        // Chuyển đổi kết quả thành danh sách Map
        List<Map<String, Object>> topProducts = results.getContent().stream().map(record -> {
            Map<String, Object> map = new HashMap<>();
            map.put("productName", record[0]); // Tên sản phẩm
            map.put("totalQuantity", record[1]); // Tổng số lượng
            return map;
        }).collect(Collectors.toList());

        return new ResultResponse<>(topProducts, 0L); // Trả về danh sách với định dạng ResultResponse
    }


    @Override
    public ResultResponse<Long> countCompletedOrders() {
        Long completedOrderCount = orderRepo.countAllOrders();
        return new ResultResponse<>(completedOrderCount, 0L);
    }

    @Override
    public ResultResponse<Integer> getDailyRevenue() {
        Integer dailyRevenue = orderRepo.getDailyRevenue();
        return new ResultResponse<>(dailyRevenue, 0L);
    }

    @Override
    public ResultResponse<Integer> getMonthlyRevenue() {
        Integer monthlyRevenue = orderRepo.getMonthlyRevenue();
        return new ResultResponse<>(monthlyRevenue, 0L);
    }

    @Override
    public ResultResponse<Integer> getYearlyRevenue() {
        Integer yearlyRevenue = orderRepo.getYearlyRevenue();
        return new ResultResponse<>(yearlyRevenue, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalQuanNotDeleted() {
        Long totalQuanNotDeleted = productDetailRepo.getTotalQuanNotDeleted();
        return new ResultResponse<>(totalQuanNotDeleted, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalQuanDeleted() {
        Long totalQuanDeleted = productDetailRepo.getTotalQuanDeleted();
        return new ResultResponse<>(totalQuanDeleted, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalAoNotDeleted() {
        Long totalAoNotDeleted = productDetailRepo.getTotalAoNotDeleted();
        return new ResultResponse<>(totalAoNotDeleted, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalAoDeleted() {
        Long totalAoDeleted = productDetailRepo.getTotalAoDeleted();
        return new ResultResponse<>(totalAoDeleted, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalQuan() {
        Long totalQuan = productDetailRepo.getTotalQuan();
        return new ResultResponse<>(totalQuan, 0L);
    }

    @Override
    public ResultResponse<Long> getTotalAo() {
        Long totalAo = productDetailRepo.getTotalAo();
        return new ResultResponse<>(totalAo, 0L);
    }

    @Override
    public ResultResponse<List<Map<String, Object>>> findListDailyRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        // Gọi repository với LocalDateTime
        List<Object[]> rawResults = orderRepo.findListDailyRevenueByDateRange(startDate, endDate);

        // Chuyển đổi dữ liệu thô thành danh sách Map
        List<Map<String, Object>> formattedResults = rawResults.stream()
                .map(record -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("saleDate", record[0] != null ? record[0] : "N/A");
                    map.put("totalRevenue", record[1] != null ? record[1] : 0);
                    return map;
                })
                .collect(Collectors.toList());

        return new ResultResponse<>(formattedResults, (long) formattedResults.size());
    }

    @Override
    public ResultResponse<List<Map<String, Object>>> getProfitByProduct(int page, int size) {
        // Tạo Pageable từ các tham số phân trang
        Pageable pageable = PageRequest.of(page - 1, size); // page - 1 vì Spring Data JPA bắt đầu từ 0

        // Gọi query phân trang từ repository
        Page<Object[]> results = historyRepo.getProfitByProduct(pageable);

        // Chuyển đổi kết quả thành danh sách Map
        List<Map<String, Object>> profitByProduct = results.stream().map(record -> {
            Map<String, Object> map = new HashMap<>();
            map.put("productId", record[0]);  // productId (ID sản phẩm)
            map.put("productName", record[1]);  // productName (Tên sản phẩm)
            map.put("profit", record[2]);  // profit (Lợi nhuận)
            return map;
        }).collect(Collectors.toList());

        // Trả về kết quả phân trang
        return new ResultResponse<>(profitByProduct, results.getTotalElements());
    }
}
