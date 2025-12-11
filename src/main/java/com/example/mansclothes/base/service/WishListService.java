package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.request.wishlist.WishListAddRequest;
import com.example.mansclothes.dto.request.wishlist.WishListRequestChangeQuantity;

import java.util.Map;

public interface WishListService {
    Map<String, Object> getWistList();

    Map<String, Object> changQuantityInWishList(WishListRequestChangeQuantity request);

    Map<String, Object> removeWishList(Long id);

    Map<String, Object> addItemToWishList(WishListAddRequest request);
}
