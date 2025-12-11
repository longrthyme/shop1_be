package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.MaterialRequest;
import jakarta.transaction.Transactional;

public interface MaterialService {
    @Transactional
    void addMaterial(MaterialRequest material);
    ResultResponse<?> finbyid(Long id);
    ResultResponse<?> getallResultResponse(int page, int size, String sortBy);
    @Transactional
    void updateMaterial(Long id, MaterialRequest material);
    @Transactional
    void deleteMaterial(Long id);
}
