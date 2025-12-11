package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.entity.ProductDetail;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class ProductSpecificationUser {
    public static Specification<Product> hasMaterialId(Long materialId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("material").get("id"), materialId);
    }

public static Specification<Product> hasPriceInProductDetail(Double minPrice, Double maxPrice) {
    return (root, query, criteriaBuilder) -> {
        // Thực hiện join với bảng ProductDetail
        Join<Product, ProductDetail> productDetails = root.join("productDetails", JoinType.INNER);

        // Kiểm tra giá trị minPrice và maxPrice
        if (minPrice == null && maxPrice == null) {
            return criteriaBuilder.conjunction();  // Không lọc nếu không có giá trị
        }
        if (minPrice != null && maxPrice != null) {
            // Lọc trong khoảng giá
            return criteriaBuilder.between(productDetails.get("price"), minPrice, maxPrice);
        } else if (minPrice != null) {
            // Lọc theo giá tối thiểu
            return criteriaBuilder.greaterThanOrEqualTo(productDetails.get("price"), minPrice);
        } else {
            // Lọc theo giá tối đa
            return criteriaBuilder.lessThanOrEqualTo(productDetails.get("price"), maxPrice);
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

    public static Specification<Product> hasSizeIds(List<Long> sizeIds) {
        return (root, query, criteriaBuilder) -> {
            if (sizeIds == null || sizeIds.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            Join<Object, Object> productDetails = root.join("productDetails");
            CriteriaBuilder.In<Long> inClause = criteriaBuilder.in(productDetails.get("size").get("id"));
            for (Long sizeId : sizeIds) {
                inClause.value(sizeId);
            }
            return inClause;
        };
    }

    public static Specification<Product> hasColorIds(List<Long> colorIds) {
        return (root, query, criteriaBuilder) -> {
            if (colorIds == null || colorIds.isEmpty()) {
                return criteriaBuilder.conjunction(); // Không lọc nếu không có colorIds
            }
            Join<Object, Object> productDetails = root.join("productDetails"); // Join với bảng ProductDetail
            return productDetails.get("color").get("id").in(colorIds); // Điều kiện `IN` trực tiếp
        };
    }




}
