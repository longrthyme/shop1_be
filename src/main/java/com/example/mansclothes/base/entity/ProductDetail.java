package com.example.mansclothes.base.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Setter
@Getter
public class ProductDetail extends BaseEntity {
    @ManyToOne(cascade = CascadeType.ALL)
    private Size size;
    @ManyToOne(cascade = CascadeType.ALL)
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @JsonBackReference

    private Product product;

    private Integer price;

    private Integer inputPrice;

    private Integer quantity;
    @Lob
    private String image;

    @Transient
    private String imageBase64;


    private Boolean isDeleted;



    @Override
    public void preUpdate() {
        synchronized (this) {
            if (quantity == null) {
                quantity = 0;
            }
            if (isDeleted == null) {
                isDeleted = false;
            }
            if (quantity < 0) {
                quantity = 0;
            }
        }
    }
}
