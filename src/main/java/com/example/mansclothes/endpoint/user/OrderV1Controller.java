package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.service.OrderService;
import com.example.mansclothes.dto.request.OrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/all/order")
@CrossOrigin
@RequiredArgsConstructor
public class OrderV1Controller {
    private final OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest) throws Exception {
        orderService.createOrder(orderRequest);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user")
    public ResponseEntity<?> getOrderDetailsKH() {
        return ResponseEntity.ok(orderService.getOrderDetailsKH());
    }

    @GetMapping
    public ResponseEntity<?> getOrderByUserId(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                              @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        return ResponseEntity.ok(orderService.getOrderByUserId(page, limit));
    }

    @PostMapping("/updateStatus/{id}")
    public ResponseEntity<?> updateStatusOrder(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateStatusOrderForUssr(id,status));
    }

}
