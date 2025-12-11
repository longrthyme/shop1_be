package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.service.WishListService;
import com.example.mansclothes.dto.request.wishlist.WishListAddRequest;
import com.example.mansclothes.dto.request.wishlist.WishListRequestChangeQuantity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/v1/wishlist")
@RestController
@RequiredArgsConstructor
public class WishListV1Controller {

    private final WishListService wishListService;

    @GetMapping
    public ResponseEntity<?> getWishList() {
        return ResponseEntity.ok(wishListService.getWistList());
    }

    @PostMapping ("/changeQuantity")
    public ResponseEntity<?> changeQuantityWishList(@RequestBody WishListRequestChangeQuantity request) {
        return ResponseEntity.ok(wishListService.changQuantityInWishList(request));
    }

    @DeleteMapping ("/remove/{id}")
    public ResponseEntity<?> removeWistList(@PathVariable Long id) {
        return ResponseEntity.ok(wishListService.removeWishList(id));
    }
    @PostMapping ("/add")
    public ResponseEntity<?> addItemToWishList(@RequestBody WishListAddRequest request) {
        return ResponseEntity.ok(wishListService.addItemToWishList(request));
    }
}
