package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductDetailHistoryRequest;

public interface ProductDetailHistorySerVice {
    ResultResponse<?> getAllPDHistory(int page, int size, String sortBy);

    void addProductQuantity(Long productDetailId, ProductDetailHistoryRequest request);

    ResultResponse<?> getAllPDHistoryByPDID(int page, int limit, String sortBy, Long PDid);
}
