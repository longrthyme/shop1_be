package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.base.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    //    Boolean existsByName(String name);
    boolean existsByName(String name);

    Product findByName(String name);

    @Query("SELECT p, SUM(od.quantity) AS totalQuantity " +
            "FROM OrderDetail od " +
            "JOIN od.productDetail pd " +
            "JOIN pd.product p " +
            "JOIN od.order o " +
            "WHERE o.status = 'COMPLETED' " +
            "GROUP BY p.id " +
            "ORDER BY totalQuantity DESC")
    Page<Object[]> findTop5ProductsByCompletedOrders(Pageable pageable);



}
