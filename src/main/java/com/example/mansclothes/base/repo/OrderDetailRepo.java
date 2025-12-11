package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.OrderDetail;
import com.example.mansclothes.dto.response.OrderResponse.OrderDetailProductReponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderDetailRepo extends JpaRepository<OrderDetail, Integer> {
    @Query(value = "select new com.example.mansclothes.dto.response.OrderResponse.OrderDetailProductReponse(od.id,p.name,pd.id,s.name,c.name,od.quantity,od.price,pd.image) from Product p join p.productDetails pd on p.id =pd.product.id join OrderDetail od on pd.id = od.productDetail.id join Size s on pd.size.id = s.id join Color c on pd.color.id = c.id join Order o on o.id = od.order.id where o.id =?1")
    List<OrderDetailProductReponse> getOrderDetailsByOrderId(Long orderId);

    List<OrderDetail> findAllByOrderId(Long id);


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
