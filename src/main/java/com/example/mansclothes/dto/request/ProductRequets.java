package com.example.mansclothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequets {

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Length(max = 100, message = "Tên sản phẩm phải nhỏ hơn 100 ký tự")
//    @Pattern(regexp = "^[a-zA-Z0-9 ]+$", message = "Tên không được chứa ký tự đặc biệt")
//    \\p{L}: Cho phép các ký tự chữ của tất cả các ngôn ngữ.
//    \\s: Cho phép khoảng trắng.
//    \\-\\.,: Cho phép dấu gạch ngang, dấu chấm và dấu phẩy.
    @Pattern(regexp = "^[\\p{L}0-9\\s\\-\\.,]+$", message = "Tên không được chứa ký tự đặc biệt")
    private String name;


    @Length(max = 1000, message = "Mô tả phải nhỏ hơn 1000 ký tự")
    private String description;



    @Positive(message = "Phần trăm giảm giá phải là số dương")
    private Integer discountPercent;

    private String status;

    private String imageBase64;

    @NotNull(message = "Thể loại không được để trống")
    private Long categoryId;

    @NotNull(message = "Thương hiệu không được để trống")
    private Long brandId;

    private List<Long> tagIds;

    private Long materialId;

    private boolean isDeleted;

}
