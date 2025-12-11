package com.example.mansclothes.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ProductDetailRequets {
    @NotBlank(message = "Kích thước không được để trống")
    private Long sizeId;

    @NotBlank(message = "Màu sắc không được để trống")
    private Long colorId;

    @NotNull(message = "Số lượng không được để trống")
    @Positive(message = "Số lượng phải là số dương")
    private Integer quantity;

    private Integer price;

    private Integer inputPrice;

    @NotNull(message = "Ảnh không được để trống")
    private String image;

    private boolean isDeleted;

    private Long productId;
}
