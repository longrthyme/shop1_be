package com.example.mansclothes.base.repo;


import com.example.mansclothes.base.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepo extends JpaRepository<Review, Long> {
    // Kiểm tra nếu người dùng đã đánh giá sản phẩm
    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);
}
