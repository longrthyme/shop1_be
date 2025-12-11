package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductDetailRequets;
import jakarta.transaction.Transactional;

public interface ProductDetailService {
    @Transactional

    void addProductDetail(ProductDetailRequets request);

    @Transactional
    void updateProductDetail(Long id, ProductDetailRequets request);

    @Transactional
    void deleteProductDetail(Long id);

    ResultResponse<?> getProductDetailByProductId(Long productId, int page, int size, String sortBy);

    ResultResponse<?> getProductDetailById(Long id);

    ResultResponse<?> getAllProductDetail(int page, int size, String sortBy);

    ResultResponse<?> searchProductDetailsByName(String productName, int page, int size);

    ProductDetail findById(Long productDetailId);
}
