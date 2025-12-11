package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;
import com.example.mansclothes.dto.request.SizeRequest;
import com.example.mansclothes.dto.response.SizeResponse;

import java.util.List;

public interface SizeService {
    SizeResponse add(SizeRequest sizeRequest);

    ResultResponse<?> getAllSize(int page, int size, String sortBy);

    void updateSize(Long id, SizeRequest sizeRequest);

    void deleteSize(Long id);
}
