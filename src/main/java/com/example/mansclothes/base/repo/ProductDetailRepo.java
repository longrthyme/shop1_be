package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.base.entity.Size;
import jakarta.transaction.Transactional;
import com.example.mansclothes.base.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface    ProductDetailRepo extends JpaRepository<ProductDetail, Long> {

    ProductDetail findBySizeAndColorAndProduct(Size size, Color color, Product product);

    Page<ProductDetail> findByProductId(Long productId, Pageable pageable);

    List<ProductDetail> findAllByIdIn(List<Long> listProductId);

    @Modifying
    @Transactional
    @Query("UPDATE ProductDetail p SET p.quantity = p.quantity - :quantity WHERE p.id = :productDetailId AND p.quantity >= :quantity")
    int reduceStock(@Param("productDetailId") Long productDetailId, @Param("quantity") int quantity);


    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'QUAN' AND pd.isDeleted = false")
    Long getTotalQuanNotDeleted();

    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'QUAN' AND pd.isDeleted = true")
    Long getTotalQuanDeleted();

    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'AO' AND pd.isDeleted = false")
    Long getTotalAoNotDeleted();

    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'AO' AND pd.isDeleted = true")
    Long getTotalAoDeleted();

    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'QUAN'")
    Long getTotalQuan();

    //ai ton kho
    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd " +
            "JOIN pd.product p " +
            "WHERE p.category.type = 'AO'")
    Long getTotalAo();

// gọi tổng sl của 1 sản phẩm
    @Query("SELECT SUM(pd.quantity) FROM ProductDetail pd WHERE pd.product.id = :productId AND pd.isDeleted = false")
    Optional<Integer> findTotalQuantityByProductId(@Param("productId") Long productId);

//gọi sl spct
@Query("SELECT pd.quantity FROM ProductDetail pd WHERE pd.id = :productDetailId AND pd.isDeleted = false")
Optional<Integer> findQuantityByProductDetailId(@Param("productDetailId") Long productDetailId);


    @Query("SELECT pd FROM ProductDetail pd WHERE LOWER(pd.product.name) LIKE LOWER(CONCAT('%', :productName, '%'))")
    Page<ProductDetail> findByProductName(
            @Param("productName") String productName,
            Pageable pageable
    );

    @Query("SELECT pd.price FROM ProductDetail pd WHERE pd.product.id = :productId AND pd.isDeleted = false")
    List<Integer> findPriceByProductId(@Param("productId") Long productId);

    Optional<ProductDetail> findByProductIdAndSizeIdAndColorId(Long productId, Long sizeId, Long colorId);



}
