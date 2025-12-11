package com.example.mansclothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Setter
@Getter
@AllArgsConstructor
// tạo colorRequest(đầu vào của color)
public class ColorRequest {
    @NotBlank(message = "không được để trống")
    @Length(max = 100, message = "Tên brand nhỏ hơn 100 ký tự")
    @Pattern(regexp = "^[a-zA-Z0-9 ]+$", message = "Tên không được chứa ký tự đặc biệt")
    private String name;
    private String code;
    private int status ;
    private boolean isDeleted;
}
