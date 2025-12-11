package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.TimeLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TimeLineRepo extends JpaRepository<TimeLine, Long> {
  @Query("SELECT new TimeLine(t.createAt,t.createdBy,t.status,t.note)" +
          "      FROM TimeLine t " +
          "WHERE t.status IN (:statuses) AND t.order.id = :orderId" +
          "  AND t.createAt = ( SELECT MAX(t2.createAt) " +
          "      FROM TimeLine t2 " +
          "      WHERE t2.status = t.status AND t2.order.id = t.order.id " +
          "  )")
  List<TimeLine> findAllByStatus(List<String> statuses, Long orderId);

  @Query("SELECT new TimeLine(t.createAt,t.createdBy,t.status,t.note)" +
          "      FROM TimeLine t " +
          "WHERE  t.order.id = :orderId")
  List<TimeLine> findAllByOrderId(Long orderId);
}
