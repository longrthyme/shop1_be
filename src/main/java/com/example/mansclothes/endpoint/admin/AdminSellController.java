package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.base.service.OrderService;
import com.example.mansclothes.base.service.ProductDetailService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.OrderOffRequest;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/v1/sell")
public class AdminSellController {
@Autowired
ProductDetailService productDetailService;
    @Autowired
    private OrderService orderService;

    // API để thêm đơn hàng mới

    @PostMapping(value = "/order", consumes = "application/json", produces = "application/json")
    public ResponseEntity<ResultResponse<Order>> addOrder(@RequestBody OrderOffRequest orderRequest) {
        ResultResponse<Order> response = orderService.addOrder(orderRequest);

    // Kiểm tra trực tiếp thuộc tính success
            return ResponseEntity.ok(response);


    }
    @GetMapping("/check/{productDetailId}")
    public ResponseEntity<Map<String, Integer>> checkProductStock(@PathVariable Long productDetailId) {
        ProductDetail productDetail = productDetailService.findById(productDetailId);
        if (productDetail == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        Map<String, Integer> response = new HashMap<>();
        response.put("stockQuantity", productDetail.getQuantity());
        return ResponseEntity.ok(response);
    }


}
