package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Category;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CategoryRepo extends JpaRepository<Category, Long> {
    /**
     *  kiểm tra xem category có được gán với record trong product nào không
     * ->> nếu có trả ra 1 --> xoá mềm
     * ->> nếu không trả ra 0 --> xoá cứng
     * */
    @Query(value = "select exists (select 1 from product inner join  category on product.category_id = category.id where product.category_id = :id)", nativeQuery = true)
    int existsProductByCategory(@Param("id") Long id);

    boolean existsByName(String name);

    @Query("select b from Category b where b.name like ?1")
    Page<Category> search(String s, Pageable pageable);
}
