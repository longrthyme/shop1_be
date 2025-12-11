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
public class Color extends BaseEntity {
    private String name;
    private String code;
    private int status ;
    @OneToMany(mappedBy = "color")
    @JsonIgnore
    private List<ProductDetail> productDetailList;
}
