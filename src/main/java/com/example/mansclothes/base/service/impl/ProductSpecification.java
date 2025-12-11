package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.entity.ProductDetail;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecification {
    public static Specification<Product> hasMaterialId(Long materialId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("material").get("id"), materialId);
    }

    public static Specification<Product> hasDynamicPrice(Double minPrice, Double maxPrice, String priceType) {
        return (root, query, criteriaBuilder) -> {
            // Thực hiện kết nối với ProductDetail
            Join<Product, ProductDetail> productDetailJoin = root.join("productDetails", JoinType.INNER);

            // Xác định trường giá dựa trên priceType
            String resolvedPriceField = (priceType != null && (priceType.equals("price") || priceType.equals("inputPrice")))
                    ? priceType
                    : "price"; // Giá trị mặc định là "price"

            if (minPrice == null && maxPrice == null) {
                return criteriaBuilder.conjunction(); // Không có điều kiện lọc
            }
            if (minPrice != null && maxPrice != null) {
                return criteriaBuilder.between(productDetailJoin.get(resolvedPriceField), minPrice, maxPrice); // Lọc theo khoảng giá
            } else if (minPrice != null) {
                return criteriaBuilder.greaterThanOrEqualTo(productDetailJoin.get(resolvedPriceField), minPrice); // Lọc theo giá tối thiểu
            } else {
                return criteriaBuilder.lessThanOrEqualTo(productDetailJoin.get(resolvedPriceField), maxPrice); // Lọc theo giá tối đa
            }
        };
    }

    // Điều kiện lọc theo thương hiệu (brand) dựa trên ID
    public static Specification<Product> hasBrandId(Long brandId) {
        return (root, query, criteriaBuilder) -> {
            if (brandId == null) {
                return criteriaBuilder.conjunction();  // Không lọc theo brand nếu brandId không có
            }
            return criteriaBuilder.equal(root.get("brand").get("id"), brandId);  // Lọc theo brandId
        };
    }
    // Phương thức mới để kiểm tra theo status

    // Điều kiện lọc theo loại sản phẩm (category) dựa trên ID
    public static Specification<Product> hasCategoryId(Long categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) {
                return criteriaBuilder.conjunction();  // Không lọc theo category nếu categoryId không có
            }
            return criteriaBuilder.equal(root.get("category").get("id"), categoryId);  // Lọc theo categoryId
        };
    }

    public static Specification<Product> hasStatus(String status) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<Product> hasActiveCategory() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("category").get("isDeleted"), false);
    }

    public static Specification<Product> hasActiveCBrand() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("brand").get("isDeleted"), false);
    }

    public static Specification<Product> hasActiveMaterial() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("material").get("isDeleted"), false);
    }

    public static Specification<Product> hasNameContaining(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

}
