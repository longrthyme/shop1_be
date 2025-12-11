package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BrandRepo extends JpaRepository<Brand, Long> {


    @Query(value = "select exists (select 1 from product inner join  brand on product.brand_id = brand.id where product.brand_id = :id)", nativeQuery = true)
    int existsProductByBrand(@Param("id") Long id);

    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);

    @Query("select b from Brand b where b.name like ?1")
    Page<Brand> search(String search, Pageable pageable);

}
