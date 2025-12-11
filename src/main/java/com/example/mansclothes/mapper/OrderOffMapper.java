package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.base.repo.VoucherRepo;
import com.example.mansclothes.base.service.ProductDetailService;
import com.example.mansclothes.dto.request.OrderDetailOffRequest;
import com.example.mansclothes.dto.request.OrderOffRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderOffMapper {

    @Autowired
    private VoucherRepo voucherRepo;

    @Autowired
    private ProductDetailService productDetailService;

    @Autowired
    private UserRepo userRepo;

    public Order toEntity(OrderOffRequest orderRequest) {
        Order order = new Order();

        // Set basic properties
        order.setDiscount(orderRequest.getDiscount());
        order.setFinalTotal(orderRequest.getFinalTotal());
        order.setPaymentMethod(orderRequest.getPaymentMethod());
        order.setShippingFee(orderRequest.getShippingFee());
        order.setStatus(orderRequest.getStatus());
        // Fetch and set Voucher if present
        if (orderRequest.getVoucherId() != null) {
            Voucher voucher = voucherRepo.findById(orderRequest.getVoucherId())
                    .orElseThrow(() -> new RuntimeException("Voucher not found with ID: " + orderRequest.getVoucherId()));
            order.setVoucher(voucher);
        }

        // Fetch and set User if present
        if (orderRequest.getUserId() != null) {
            User user = userRepo.findById(orderRequest.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + orderRequest.getUserId()));
            order.setUser(user);
        }

        // Set order details
        List<OrderDetail> orderDetails = orderRequest.getOrderDetails().stream()
                .map(detailRequest -> toOrderDetailEntity(order, detailRequest))
                .collect(Collectors.toList());
        order.setOrderDetails(orderDetails);

        return order;
    }

    private OrderDetail toOrderDetailEntity(Order order,OrderDetailOffRequest detailRequest) {
        OrderDetail orderDetail = new OrderDetail();

        // Fetch and set ProductDetail if present
        ProductDetail productDetail = productDetailService.findById(detailRequest.getProductDetailId());
        if (productDetail == null) {
            throw new RuntimeException("ProductDetail not found with ID: " + detailRequest.getProductDetailId());
        }
        orderDetail.setProductDetail(productDetail);

        // Set price, quantity, and total
        orderDetail.setPrice(detailRequest.getPrice());
        orderDetail.setQuantity(detailRequest.getQuantity());
        orderDetail.setTotal(detailRequest.getTotal());
        orderDetail.setOrder(order);
        return orderDetail;
    }
}
