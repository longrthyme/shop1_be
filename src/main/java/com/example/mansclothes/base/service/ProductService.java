package com.example.mansclothes.base.service;


import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductRequets;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


public interface ProductService {
    //void addProduct(ProductRequets requets);

    void updateProduct(Long id, ProductRequets requets);

    void deleteProduct(Long id);

    void deactivateProductStatus(Long id);

    Product getProductById(Long id);

    ResultResponse<?> getAllProductsUser(int page, int size, String sortBy, Long brandId, Long categoryId , Long materialId,Double minPrice, Double maxPrice, String name,List<Long> sizeIds,   List<Long> colorIds);

    ResultResponse<?> getAllProduct(int page, int size, String sortBy, Long brandId, Long categoryId, Long materialId, Double minPrice, Double maxPrice,String name,String priceType);
    List<Product> getAll();

    List<Product> getNewProduct(int limit);

    Integer getTotalQuantityByProductId(Long productId);

    String getProductPrice(Long productId);

    Integer getProductPriceBySizeColor(Long productId, Long sizeId, Long colorId);

    List<Map<String, Object>> getTop5ProductsSold();

    Integer getAvailableQuantityByProductDetailId(Long productDetailId);
}
