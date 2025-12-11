package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.ProductDetailHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductDetailHistoryRepo extends JpaRepository<ProductDetailHistory,Long> {
    Page<ProductDetailHistory> findAllByProductDetailId(Pageable pageable,Long PDid);

    @Query(value = "SELECT " +
            "    pd.id AS productId, " +
            "    p.name AS productName, " +
            "    SUM(DISTINCT od.total) - ((SUM(pdh.purchase_price * pdh.quantity_added)) / SUM(pdh.quantity_added)) * SUM(DISTINCT od.quantity) " +
            "AS profit " +
            "FROM " +
            "    `man-s-clothes-2024finally`.product_detail_history pdh " +
            "JOIN " +
            "    `man-s-clothes-2024finally`.product_detail pd ON pd.id = pdh.product_detail_id " +
            "JOIN " +
            "    `man-s-clothes-2024finally`.product p ON p.id = pd.product_id " +
            "JOIN " +
            "    `man-s-clothes-2024finally`.order_detail od ON od.product_detail_id = pd.id " +
            "JOIN " +
            "    `man-s-clothes-2024finally`.orders o ON o.id = od.order_id " +
            "WHERE " +
            "    o.status = 'COMPLETED' " +
            "GROUP BY " +
            "    p.name, pd.id", nativeQuery = true)
    Page<Object[]> getProfitByProduct(Pageable pageable);
}
