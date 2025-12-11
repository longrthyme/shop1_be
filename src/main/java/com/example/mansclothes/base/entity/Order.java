package com.example.mansclothes.base.entity;


import com.example.mansclothes.utils.Random;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Setter
@Getter
@Table(name = "orders")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends BaseEntity {
    private String code;
    private Integer total;
    private String status;
    @ManyToOne()
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;
    @ManyToOne
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Voucher voucher;
    private String email;
    private String qrCodeDesc;
    private Integer paymentMethod; // 1: COD, 2: QR code
    private String type; // 1: online, 2: offline 3: gui
    private Integer discount; // giảm giá
    private Integer shippingFee; // phí vận chuyển
    private Integer finalTotal; // tổng tiền cuối cùng
    @Temporal(TemporalType.TIMESTAMP)
    private Date deliveryDate; // ngày giao hàng
    @Temporal(TemporalType.TIMESTAMP)
    private Date expectedDeliveryDate; // ngày nhận dự kiến

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private List<OrderDetail> orderDetails = new ArrayList<>();

    @OneToMany(mappedBy = "order")
    private List<TimeLine> timeLines;
    @OneToOne
    @JoinColumn(name = "shippingAddressId")
    private ShippingAddress shippingAddress;
    @Override
    public void prePersist() {
        super.prePersist(); // Gọi phương thức prePersist của lớp cha
        this.code = Random.randomString(); // Thêm logic riêng của lớp con
    }

    public Integer calculateProfit() {
        // Tổng doanh thu từ OrderDetail
        int totalRevenue = this.orderDetails.stream()
                .mapToInt(OrderDetail::getTotal)
                .sum();

        // Tổng giá vốn từ ProductDetail
        int totalCostPrice = this.orderDetails.stream()
                .mapToInt(OrderDetail::getTotalCostPrice)
                .sum();

        // Lợi nhuận = Tổng doanh thu - Tổng giá vốn
        return totalRevenue - totalCostPrice;
    }


}
