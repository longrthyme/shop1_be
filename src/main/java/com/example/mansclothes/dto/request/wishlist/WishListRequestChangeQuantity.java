package com.example.mansclothes.dto.request.wishlist;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WishListRequestChangeQuantity {
    private Long wishListId;
    private Integer quantity;
}
