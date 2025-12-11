package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.service.ProductService;
import com.example.mansclothes.dto.request.ProductRequets;
import com.example.mansclothes.dto.request.ProductRequestWrapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/v2/product")
public class ProductV2Ctrl {
    private final ProductService productService;

    public ProductV2Ctrl(ProductService productService) {
        this.productService = productService;
    }

//        public ResponseEntity<?> getAllProduct(
//                @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
//                @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
//                @RequestParam(value = "sortby", required = false) String sortBy,
//                @RequestParam(value = "brandId", required = false) Long brandId,
//                @RequestParam(value = "categoryId", required = false) Long categoryId,
//                @RequestParam(value = "materialId", required = false) Long materialId,
//                @RequestParam(value = "minPrice", required = false) Double minPrice,
//                @RequestParam(value = "maxPrice", required = false) Double maxPrice,
//                @RequestParam(value = "name", required = false) String name) {
//
//            return ResponseEntity.ok(productService.getAllProductsUser(page, limit, sortBy, brandId, categoryId, materialId, minPrice, maxPrice, name));
//        }
    @GetMapping("/findAll")
    public ResponseEntity<?> getAllProduct(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy,
            @RequestParam(value = "brandId", required = false) Long brandId,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "materialId", required = false) Long materialId,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "priceType", required = false, defaultValue = "price") String priceType
    ) {

        return ResponseEntity.ok(
                productService.getAllProduct(page, limit, sortBy, brandId, categoryId, materialId, minPrice, maxPrice, name, priceType)
        );
    }

    @GetMapping("/findbyid/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        Product c = productService.getProductById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("result", c);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@Valid @RequestBody ProductRequets request, @PathVariable Long id) {
        productService.updateProduct(id, request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/deactivate/{id}")
    public ResponseEntity<?> deactivateProduct(@PathVariable Long id) {
        productService.deactivateProductStatus(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }
}
