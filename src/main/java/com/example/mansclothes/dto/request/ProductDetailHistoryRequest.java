package com.example.mansclothes.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProductDetailHistoryRequest {
    private Long productDetailId; // ID của ProductDetail
    private Integer quantityAdded;
    private Integer purchasePrice; // Giá nhập (Integer)
    private Integer salePrice;     // Giá bán (Integer)
    private LocalDateTime importDate; // Ngày nhập (LocalDateTime)
}
