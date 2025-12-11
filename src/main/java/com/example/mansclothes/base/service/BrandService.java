package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;

public interface BrandService {
    void addBrand(BrandRequets brandRequets);

    void updateBrand(Long id, BrandRequets brandRequets);

    void deleteBrand(Long id);

    ResultResponse<?> getAllBrands(int page, int size, String sortBy);

}
