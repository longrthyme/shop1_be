package com.example.mansclothes.base.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddress extends BaseEntity {
    private String nguoiNhan;
    private String address;
    private String phone;
    @Column(name = "id_tinh_thanh")
    private String idTinhThanh;
    @Column(name = "id_quan_huyen")
    private String idQuanHuyen;
    @Column(name = "id_phuong_xa")
    private String idPhuongXa;
    private String note;
}
