package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.ProductDetailHistory;
import com.example.mansclothes.dto.response.PDHistoryResponse;

public class PDHistoryMapper {
    public static PDHistoryResponse toDTO(ProductDetailHistory history) {
        PDHistoryResponse dto = new PDHistoryResponse();
        dto.setId(history.getId());
        dto.setProductName(history.getProductDetail().getProduct().getName());
        dto.setProductDetailImage(history.getProductDetail().getImage());
        dto.setPurchasePrice(history.getPurchasePrice());
        dto.setCategoryName(history.getProductDetail().getProduct().getCategory().getName());
        dto.setColorName(history.getProductDetail().getColor().getName());
        dto.setBrandName(history.getProductDetail().getProduct().getBrand().getName());
        dto.setSizeName(history.getProductDetail().getSize().getName());
        dto.setMaterialName(history.getProductDetail().getProduct().getMaterial().getName());
        dto.setQuantityAdded(history.getQuantityAdded());
        dto.setCreatedBy(history.getCreatedBy());
        dto.setImportDate(history.getImportDate());
        return dto;
    }
}
