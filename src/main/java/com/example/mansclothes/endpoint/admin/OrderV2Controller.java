package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.OrderService;
import com.example.mansclothes.dto.request.ShippingUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/order")
@RequiredArgsConstructor
public class OrderV2Controller {
    final OrderService orderService;
    @GetMapping
    public ResponseEntity<?> getOrderByStatus(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(orderService.getOrderByStatus(status, search, type, page, limit));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderByID(id));
    }

    @PostMapping("/updateStatus/{id}")
    public ResponseEntity<?> updateStatusOrder(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateStatusOrder(id,status));
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<?> updateStatusOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.History(id));
    }

    @PostMapping("/updateShipping/{id}")
    public ResponseEntity<?> updateShipping(@PathVariable Long id, @RequestBody ShippingUpdate shippingUpdate) {
        return ResponseEntity.ok(orderService.updateShippingAddress(id, shippingUpdate));
    }


}
