package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.repo.BrandRepo;
import com.example.mansclothes.dto.request.ProductRequets;

import java.util.ArrayList;
import java.util.List;

public class ProductMapper {
    public static Product MapperProductEntity(ProductRequets productRequets, Brand brand, Category category, List<TagContent> tags, Material material) {
        Product product = new Product();
        product.setName(productRequets.getName());
        product.setDescription(productRequets.getDescription());
        product.setDiscountPercent(productRequets.getDiscountPercent());
        product.setStatus(productRequets.getStatus());
        product.setBrand(brand);
        product.setCategory(category);
        product.setTags(tags);
        product.setMaterial(material);
        product.setIsDeleted(productRequets.isDeleted());

        return product;
    }
}


