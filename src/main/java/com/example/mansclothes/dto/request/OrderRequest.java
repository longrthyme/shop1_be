package com.example.mansclothes.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class OrderRequest {
    private String nguoiNhan;
    private String phone;
    private String email;
    private String type;
    private String idTinhThanh;
    private String idQuanHuyen;
    private String idPhuongXa;
    private String address;
    private String note;
    private Integer shippingFee;
    private List<Long> cartIdList;
    private String voucherCode;
    private String status;
}
