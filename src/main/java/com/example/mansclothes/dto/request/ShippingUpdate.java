package com.example.mansclothes.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ShippingUpdate {
    private long id;
    private String nguoiNhan;
    private String phone;
    private String idTinhThanh;
    private String idQuanHuyen;
    private String idPhuongXa;
    private String address;
    private Integer newShipping;
}
