package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.ProductDetailService;
import com.example.mansclothes.dto.request.ProductDetailRequets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/product-detail")
@RequiredArgsConstructor
@CrossOrigin
public class ProductDetailV2Ctrl {
    private final ProductDetailService service;

    @GetMapping("/findByProductId/{productId}")
    public ResponseEntity<?> getProductDetailByProductId(
            @PathVariable(value = "productId") Long productId,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(service.getProductDetailByProductId(productId, page, limit, sortBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductDetailById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getProductDetailById(id));
    }

    @GetMapping("/search-by-name")
    public ResponseEntity<?> searchProductDetailsByName(
            @RequestParam(value = "name", required = true) String productName,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.searchProductDetailsByName(productName, page, size));
    }

    @GetMapping("/getAllProductdetail")
    public ResponseEntity<?> getProductDetailByProductId(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "5") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(service.getAllProductDetail( page, limit, sortBy));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProductDetail(@RequestBody ProductDetailRequets request) {
        service.addProductDetail(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProductDetail(@RequestBody ProductDetailRequets request, @PathVariable Long id) {
        service.updateProductDetail(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProductDetail(@PathVariable Long id) {
        service.deleteProductDetail(id);
        return ResponseEntity.ok().build();
    }
}
