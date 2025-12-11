package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoucherRepo extends JpaRepository<Voucher, Long> {
    Boolean existsByName(String name);
    Optional<Voucher> findByCode(String code);


    @Query("SELECT v FROM Voucher v " +
            "WHERE v.minTotal <= :amount " + // Đủ điều kiện giá trị đơn hàng tối thiểu
            "AND v.startDate <= :now " + // Đã đến/qua ngày bắt đầu
            "AND v.endDate >= :now " + // Chưa hết hạn
            "AND v.usage < v.maxUsage " + // Vẫn còn lượt sử dụng
            "AND v.status = :activeStatus " + // Trạng thái là ACTIVE
            "ORDER BY v.minTotal ASC" ) // (Tùy chọn) Sắp xếp để ưu tiên voucher dễ áp dụng hơn
    List<Voucher> findAvailableVouchers(
            @Param("amount" ) Integer amount,
            @Param("now" ) Date now,
                    @Param("activeStatus")  String activeStatus
                    );
}
