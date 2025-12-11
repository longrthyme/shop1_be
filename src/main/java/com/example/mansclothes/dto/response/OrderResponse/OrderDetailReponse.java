package com.example.mansclothes.dto.response.OrderResponse;

import com.example.mansclothes.base.entity.OrderDetail;
import com.example.mansclothes.base.entity.ShippingAddress;
import com.example.mansclothes.base.entity.TimeLine;
import com.example.mansclothes.base.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailReponse {
    private Long orderId;
    private String code;
    private String status;
    private Integer shippingFee;
    private Integer total;
    private Integer finalTotal;
    private String type;
    private List<TimeLine> timeLines;
    private User user;
    private ShippingAddress shippingAddress;
    private List<OrderDetailProductReponse> orderDetailProductReponses;
}
