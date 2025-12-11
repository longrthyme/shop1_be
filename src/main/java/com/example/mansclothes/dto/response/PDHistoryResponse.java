package com.example.mansclothes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PDHistoryResponse {
    private Long id;
    private String productName;         // Tên sản phẩm
    private String productDetailImage;  // Hình ảnh sản phẩm (của ProductDetail)
    private Integer purchasePrice;
    private String categoryName;        // Tên danh mục
    private String colorName;           // Tên màu
    private String brandName;           // Tên thương hiệu
    private String sizeName;            // Tên kích cỡ
    private String materialName;        // Tên chất liệu
    private int quantityAdded;          // Số lượng nhập
    private String createdBy;           // Người tạo
    private LocalDateTime importDate;  // Ngày tạo
}
