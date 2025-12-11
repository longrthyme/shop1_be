package com.example.mansclothes.base.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Setter
@Getter
public class Size extends BaseEntity {
    private String name;
    private String description;
    private int status ;
    @OneToMany(mappedBy = "size")
    @JsonIgnore
    List<ProductDetail> productDetailList;
}
