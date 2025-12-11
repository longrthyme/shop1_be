package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.ProductDetailHistorySerVice;
import com.example.mansclothes.dto.request.ProductDetailHistoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v2/product-detail-history")
@RequiredArgsConstructor
@CrossOrigin
public class ProductDetailHistoryV2Controller {
    private final ProductDetailHistorySerVice productDetailHistorySerVice;

    @GetMapping("/get-all")
    public ResponseEntity<?> getPDHistoryByProductId(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(productDetailHistorySerVice.getAllPDHistory( page, limit, sortBy));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProductQuantity(
            @PathVariable Long id,
            @RequestBody ProductDetailHistoryRequest request) {
        // Gọi service để xử lý cập nhật số lượng và lịch sử
        productDetailHistorySerVice.addProductQuantity(id, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-by-id/{PDId}")
    public ResponseEntity<?> getPDHistoryByPDId(
            @PathVariable(value = "PDId") Long PDId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(productDetailHistorySerVice.getAllPDHistoryByPDID( page, limit, sortBy ,PDId));
    }

}
