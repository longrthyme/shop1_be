package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.CategoryRequest;
import jakarta.transaction.Transactional;

import java.util.UUID;

public interface CategoryService {

    void addCategory(CategoryRequest request);

    void updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);

    ResultResponse<?> getAllCategory(int page, int size, String sortBy);

    ResultResponse<?> findCategoryById(Long id);



}
