package com.example.mansclothes.base.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class Brand extends BaseEntity {
    private String name;
    private String description;

}
