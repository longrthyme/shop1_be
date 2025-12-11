package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.HistoryPay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface HistoryPayRepo extends JpaRepository<HistoryPay, Long> {

    @Query("select h from HistoryPay h where h.vnpOrderInfo = ?1")
    Optional<HistoryPay> findByVnpOrderInfo(String vnpOrderInfo);
}
