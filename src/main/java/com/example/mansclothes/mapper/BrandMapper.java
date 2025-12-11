package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.dto.request.BrandRequets;

public class BrandMapper {
   public static Brand MapperEntity(BrandRequets requets){
       Brand brand = new Brand();
       brand.setName(requets.getName());
       brand.setDescription(requets.getDescription());
       brand.setIsDeleted(requets.isDeleted());
       return brand;
   }
}
