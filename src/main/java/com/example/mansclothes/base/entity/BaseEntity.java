package com.example.mansclothes.base.entity;

import com.example.mansclothes.utils.SecurityUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createAt;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updateAt;
    private String updatedBy;
    private Boolean isDeleted;

    @PreUpdate
    public void preUpdate() {
        this.updateAt = LocalDateTime.now();
        this.updatedBy = SecurityUtils.getUserName();
    }

    @PrePersist
    public void prePersist() {
        this.createAt = LocalDateTime.now();
        this.createdBy = SecurityUtils.getUserName();
        this.updateAt = LocalDateTime.now();
        this.updatedBy = SecurityUtils.getUserName();
        this.isDeleted = false;
    }
}
