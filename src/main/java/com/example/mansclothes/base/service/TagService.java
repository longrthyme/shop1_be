package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.TagContent;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.TagContentRequest;
import jakarta.transaction.Transactional;

public interface TagService {
    @Transactional
    void add(TagContentRequest tagContentRequest);
    @Transactional
    void update(Long id,TagContentRequest tagContentRequest);
    @Transactional
    void delete(Long id);
    ResultResponse<?> getAllTags(int page, int size, String sortBy);
    ResultResponse<?> finbyId(Long id);
}
