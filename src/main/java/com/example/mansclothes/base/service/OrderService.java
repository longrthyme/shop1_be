package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.entity.TimeLine;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.OrderDetailOffRequest;
import com.example.mansclothes.dto.request.OrderOffRequest;
import com.example.mansclothes.dto.request.OrderRequest;
import com.example.mansclothes.dto.request.ShippingUpdate;
import com.example.mansclothes.dto.response.OrderResponse.OrderDetailReponse;
import com.example.mansclothes.dto.response.OrderResponse.OrderReponse;

import java.util.List;
import java.util.Map;

public interface OrderService {
    Map<String,String> createOrder(OrderRequest request);
    ResultResponse<Order> addOrder(OrderOffRequest orderRequest);

    ResultResponse<List<Order>>getOrderDetailsKH();

    ResultResponse<List<OrderReponse>> getOrderByUserId(int page, int size);

    ResultResponse<List<OrderReponse>> getOrderByStatus(String status,String search,String type, int page, int size);

    ResultResponse<OrderDetailReponse> getOrderByID(Long id);

    Map<String, String> updateStatusOrder(Long id, String status);

    ResultResponse<List<TimeLine>> History(Long id);

    Map<String, String> updateShippingAddress(Long id, ShippingUpdate shippingUpdate);

    Map<String, String> updateStatusOrderForUssr(Long id, String status);
}
