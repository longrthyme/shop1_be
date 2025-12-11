package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.TagContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepo extends JpaRepository<TagContent, Long> {
Boolean existsByName(String name);
}
