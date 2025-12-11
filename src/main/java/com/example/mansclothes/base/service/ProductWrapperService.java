package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.request.ProductRequestWrapper;
import jakarta.transaction.Transactional;

public interface ProductWrapperService {
    @Transactional
    void addOrUpdateProductWrapper(ProductRequestWrapper productWrapperRequest);
}
