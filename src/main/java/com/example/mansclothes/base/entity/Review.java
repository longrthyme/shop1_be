package com.example.mansclothes.base.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Entity
@Setter
@Getter
@Table(
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}) // Ràng buộc unique
)
public class Review extends BaseEntity {
    private String content;

    @Min(1) // Giá trị tối thiểu là 1
    @Max(5) // Giá trị tối đa là 5
    private Integer rating;

    @Lob
    //@Column(columnDefinition = "LONGBLOB")
    private List<String> imageUrls ;

    @Transient
    private String imageBase64;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // Ràng buộc cột user_id
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonIgnore
    private User user;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false) // Ràng buộc cột product_id
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Product product;
    private String status;
}
