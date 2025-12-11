package com.example.mansclothes.dto;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.entity.Voucher;
import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResultResponse<T> {
    private T result; // Dữ liệu trả về (ví dụ: danh sách Voucher)
    private Long totalItem; // Tổng số phần tử


    public ResultResponse(List<Voucher> activeVouchers) {
    }

    public ResultResponse(boolean b, String orderCreatedSuccessfully, Order savedOrder) {
    }


    public ResultResponse(T savedOrder, String orderCreatedSuccessfully) {
    }
}
