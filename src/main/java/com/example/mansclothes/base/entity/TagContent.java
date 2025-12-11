package com.example.mansclothes.base.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TagContent extends BaseEntity {
    private String name;
    private String tagContent;

    @ManyToMany(mappedBy = "tags")
    private List<Product> products; // Thêm liên kết với sản phẩm
}
