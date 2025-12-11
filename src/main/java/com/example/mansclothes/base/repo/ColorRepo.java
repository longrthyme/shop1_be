package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Color;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ColorRepo extends JpaRepository<Color, Long> {
    //kiểm tra có màu liên kết với sản phẩm chi tiết hay ko
    @Query(value = "select exists (select 1 from product_detail inner join  color on product_detail.color_id = color.id where product_detail.color_id = :id)", nativeQuery = true)
    int existsProductByIDColor(@Param("id") Long id);

    boolean existsByName(String name);
    boolean existsByCode(String code);

    @Query("select b from Color b where b.name like ?1")
    Page<Color> search(String search, Pageable pageable);
}
