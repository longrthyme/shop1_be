package com.example.mansclothes.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailOffRequest {
    private Long productDetailId; // ID của ProductDetail, thay cho mối quan hệ với ProductDetail entity
    private Integer price; // Giá của sản phẩm
    private Integer quantity; // Số lượng sản phẩm
    private Integer total;
    private Long orderId;
}
