package com.example.mansclothes.dto.response;

import lombok.*;

@Builder
@Getter@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WistListResponse {
    Long wishListId;
    String productName;
    Long productDetailId;
    String sizeName;
    String colorName;
    Integer quantity;
    Integer price;
    String urlImg;
}
