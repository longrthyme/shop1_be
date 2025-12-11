package com.example.mansclothes.dto.request.wishlist;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WishListAddRequest {
    private Long productDetailId;
    private Integer quantity;
}
