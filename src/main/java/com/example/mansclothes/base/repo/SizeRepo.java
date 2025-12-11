package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface SizeRepo extends JpaRepository<Size, Long> {
    @Query(value = "select exists (select 1 from product inner join  size on product.size_id = size.id where product.size_id = :id)", nativeQuery = true)
    int existsProductBySize(@Param("id") Long id);
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    @Query("select b from Size b where b.name like ?1")
    Page<Size> search(String search, Pageable pageable);
}
