package com.example.mansclothes.base.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Entity
@NoArgsConstructor
public class TimeLine extends  BaseEntity {
        public TimeLine(LocalDateTime createAt, String createdBy, String status, String note) {
                super.setCreateAt(createAt);
                super.setCreatedBy(createdBy);
                this.status = status;
                this.note = note;
        }

        String status;
        String note;
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "orderId")
        @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
        Order order;
}


