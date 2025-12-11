package com.example.mansclothes.base.entity;

import com.example.mansclothes.constant.OrderConst;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@Entity
@Setter
@Getter
public class OrderDetail extends BaseEntity {
    private Integer price;
    private Integer quantity;
    private Integer total;
    @ManyToOne
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_detail_id")
    private ProductDetail productDetail;

    public static List<OrderDetail> fromWishList(List<Wishlist> wishlists, Order order) {
        return wishlists.stream().map(wishlist -> {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setPrice(wishlist.getProductDetail().getPrice());
            orderDetail.setQuantity(wishlist.getQuantity());
            orderDetail.setTotal(wishlist.getProductDetail().getPrice() * wishlist.getQuantity());
            orderDetail.setProductDetail(wishlist.getProductDetail());
            orderDetail.setOrder(order);
            return orderDetail;
        }).collect(Collectors.toList());
    }
    public Integer getTotalCostPrice() {
        // Giá vốn = giá nhập (inputPrice) * số lượng
        return this.productDetail.getInputPrice() * this.quantity;
    }

}
