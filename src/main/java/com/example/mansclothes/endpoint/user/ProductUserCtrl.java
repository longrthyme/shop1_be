package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.service.ProductService;
import com.example.mansclothes.dto.ResultResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/user/product")
@CrossOrigin
public class ProductUserCtrl {
    private final ProductService productService;

    public ProductUserCtrl(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllProductsForUser(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "30") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy,
            @RequestParam(value = "brandId", required = false) Long brandId,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "materialId", required = false) Long materialId,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "sizeIds", required = false) List<Long> sizeIds,
            @RequestParam(value = "colorIds", required = false) List<Long> colorIds
    ) {
        return ResponseEntity.ok(productService.getAllProductsUser(page, limit, sortBy, brandId, categoryId, materialId, minPrice, maxPrice, name, sizeIds, colorIds));
    }


    @GetMapping("/productnew")
    public ResponseEntity<?> getLatestProducts(
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {

        List<Product> latestProducts = productService.getNewProduct(limit);
        return ResponseEntity.ok(latestProducts);
    }
    @GetMapping("/getTotalQuantity/{productId}")
    public ResponseEntity<?> getTotalQuantityByProductId(@PathVariable Long productId) {
        Integer totalQuantity = productService.getTotalQuantityByProductId(productId);
        return ResponseEntity.ok(totalQuantity);
    }
    @GetMapping("/getAvailableQuantity/{productDetailId}")
    public ResponseEntity<?> getAvailableQuantity(@PathVariable Long productDetailId) {
        Integer availableQuantity = productService.getAvailableQuantityByProductDetailId(productDetailId);
        return ResponseEntity.ok(availableQuantity);
    }

    @GetMapping("/all")
    public List<Product> getAll(){
        return productService.getAll();
    }
    @GetMapping("/{id}")
    public Product findProductById(@PathVariable  Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/{id}/price")
    public ResponseEntity<?> getProductPrice(@PathVariable Long id) {
            String priceRange = productService.getProductPrice(id);
            return ResponseEntity.ok(priceRange);
    }
    @GetMapping("/{productId}/price/size-color")
    public ResponseEntity<?> getPriceForSizeColor(
            @PathVariable Long productId,
            @RequestParam Long sizeId,
            @RequestParam Long colorId) {
        Integer price = productService.getProductPriceBySizeColor(productId, sizeId, colorId);
        return ResponseEntity.ok(price);
    }
    @GetMapping("/topfiveproduct")
    public ResponseEntity<List<Map<String, Object>>> getTop5SoldProducts() {
        List<Map<String, Object>> topProducts = productService.getTop5ProductsSold();
        return ResponseEntity.ok(topProducts);
    }

}

