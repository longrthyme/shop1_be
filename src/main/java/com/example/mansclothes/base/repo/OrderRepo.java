package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {
//    Page<Order> findOrderByStatusAndType(String status,String type, Pageable pageable);

    @Query("select o from Order o " +
            "left join o.user u " +
            "where (:status = 'all' or o.status = :status) " +
            "and   (:type   = 'all' or o.type   = :type) " +
            "and   (:search is null or :search = '' " +
            "       or u is null " +
            "       or u.phone like %:search% " +
            "       or u.fullName like %:search%)")
    Page<Order> findOrderByStatusAndType(@Param("status") String status,
                                         @Param("search") String search,
                                         @Param("type") String type,
                                         Pageable pageable);


    //    Page<Order> findOrderByType(String type, Pageable pageable);
    @Query("select o from Order o left join User u on o.user.id = u.id where (u.phone like %:search% or u.fullName like %:search%) and o.type=:type")
    Page<Order> findOrderByType(@Param("search") String search,@Param("type") String type, Pageable pageable);

    Page<Order> findOrderByTypeAndUserId(String type,Long userId, Pageable pageable);

    List<Order> findAllByUserId(Long userId);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'COMPLETED'")
    long countAllOrders();

    @Query("SELECT SUM(o.finalTotal - o.shippingFee) FROM Order o WHERE o.status = 'COMPLETED' AND DATE(o.createAt) = CURRENT_DATE")
    Integer getDailyRevenue();

    @Query("SELECT SUM(o.finalTotal - o.shippingFee) FROM Order o WHERE o.status = 'COMPLETED' AND MONTH(o.createAt) = MONTH(CURRENT_DATE)")
    Integer getMonthlyRevenue();

    @Query("SELECT SUM(o.finalTotal - o.shippingFee) FROM Order o WHERE o.status = 'COMPLETED' AND YEAR(o.createAt) = YEAR(CURRENT_DATE)")
    Integer getYearlyRevenue();

    @Query("SELECT FUNCTION('DATE', o.createAt) AS saleDate, SUM(o.finalTotal) AS totalRevenue " +
            "FROM Order o " +
            "WHERE o.status = 'COMPLETED' AND o.createAt BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE', o.createAt) " +
            "ORDER BY FUNCTION('DATE', o.createAt) ASC")
    List<Object[]> findListDailyRevenueByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT o FROM Order o WHERE o.status = 'COMPLETED'")

    List<Order> findAllByStatus(@Param("status") String status);
    @Query("SELECT o FROM Order o WHERE o.status = :status " +
            "AND (:date IS NULL OR DATE(o.createAt) = :date) " +
            "AND (:month IS NULL OR MONTH(o.createAt) = :month) " +
            "AND (:year IS NULL OR YEAR(o.createAt) = :year)")
    List<Order> findOrdersByDateAndStatus(@Param("status") String status,
                                          @Param("date") LocalDate date,
                                          @Param("month") Integer month,
                                          @Param("year") Integer year);


}
