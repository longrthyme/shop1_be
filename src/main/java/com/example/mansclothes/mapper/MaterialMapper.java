package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.dto.request.MaterialRequest;

public class MaterialMapper {
    public static Material mapEntity(MaterialRequest materialRequest) {
        Material material = new Material();
        material.setName(materialRequest.getName());
        material.setDescription(materialRequest.getDescription());
        return material;
    }
}
