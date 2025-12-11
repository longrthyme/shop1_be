package com.example.mansclothes.dto.response;

import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.base.entity.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductDetailReponse extends BaseReponse{
    private Long productId; // Chỉ lấy productId thay vì toàn bộ đối tượng Product
    private Integer price;
    private Integer inputPrice;
    private String productName;
    private String productType;
    private Size size;
    private Color color;
    private String brandName;
    private String materialName;
    private Integer quantity;
    private String image;
}
