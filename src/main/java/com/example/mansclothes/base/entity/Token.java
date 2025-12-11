package com.example.mansclothes.base.entity;

import com.example.mansclothes.constant.TokenType;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String token;
    /**
     * @Enumerated là một annotation trong JPA (Java Persistence API) được sử dụng để chỉ định cách một kiểu dữ liệu Enum (enum type) sẽ được lưu trữ trong cơ sở dữ liệu.
     * <p>
     * Mục đích: Annotation này được sử dụng để chỉ định cách một giá trị kiểu Enum được ánh xạ (mapping) vào cột trong cơ sở dữ liệu.
     * <p>
     * Các giá trị có thể sử dụng cho EnumType:
     * EnumType.ORDINAL: Enum sẽ được lưu dưới dạng số nguyên (int), đại diện cho thứ tự của hằng số trong enum. Ví dụ: Nếu TokenType có các giá trị BEARER, REFRESH, thì BEARER sẽ được lưu dưới dạng 0 và REFRESH sẽ là 1.
     * EnumType.STRING: Enum sẽ được lưu dưới dạng chuỗi (String) tương ứng với tên của các hằng số trong enum. Ví dụ: BEARER sẽ được lưu dưới dạng chuỗi "BEARER".
     */
//    @Enumerated(EnumType.STRING)
//    private String tokenType = TokenType.BEARER;
    private String tokenType;
    private Boolean isExpireTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId")
    @JsonBackReference
    private User user;

}
