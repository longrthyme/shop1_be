package com.example.mansclothes.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class VoucherReponse {
    @NotBlank(message = "Tên voucher không được để trống.")
    private String name;

    @NotBlank(message = "Mã voucher không được để trống.")
    private String code;

    @NotNull(message = "Giảm giá không được để trống.")
    private Integer discount;

    @NotNull(message = "Số tiền tối thiểu không được để trống.")
    private Integer minTotal;

    @NotNull(message = "Số tiền tối đa giảm không được để trống.")
    private Integer maxDiscount;

    @NotNull(message = "Số lần sử dụng tối đa không được để trống.")
    private Integer maxUsage;

    private String status;

    @NotNull(message = "Ngày bắt đầu không được để trống.")
    private Date startDate;

    @NotNull(message = "Ngày kết thúc không được để trống.")
    private Date endDate;

    private String description;

    @NotBlank(message = "Kiểu không được để trống.")
    private String type;
}
