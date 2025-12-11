package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Category;
import com.example.mansclothes.dto.request.CategoryRequest;

public class CategoryMapper {
    public static Category mapReqToEntity(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setType(request.getType());
        category.setIsDeleted(request.isDeleted());
        return category;
    }
}
