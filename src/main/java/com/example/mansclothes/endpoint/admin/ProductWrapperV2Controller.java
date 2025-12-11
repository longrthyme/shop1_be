package com.example.mansclothes.endpoint.admin;


import com.example.mansclothes.base.service.ProductWrapperService;
import com.example.mansclothes.dto.request.ProductRequestWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/product-wrapper")
@RequiredArgsConstructor
@CrossOrigin
public class ProductWrapperV2Controller {
    private final ProductWrapperService service;

    @PostMapping("/add")
    public ResponseEntity<?> addProductDetail(@RequestBody ProductRequestWrapper request) {
        service.addOrUpdateProductWrapper(request);
        return ResponseEntity.ok().build();
    }
}
