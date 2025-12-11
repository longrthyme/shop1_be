package com.example.mansclothes.dto.request;


import com.example.mansclothes.base.entity.OrderDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderOffRequest {
    private Long userId; // ID của User khách hàng
    private Integer discount; // Tien giam
    private Integer finalTotal; // tong tien
    private String status; // hoan thanh hay chua
    private Integer shippingFee; // phi van chuyen
    private Integer paymentMethod; // 1: COD, 2: QR code 3 tien mat
    private Long voucherId;
    private List<OrderDetailOffRequest> orderDetails;  // Danh sách chi tiết sản phẩm trong đơn hàng
}

