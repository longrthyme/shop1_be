package com.example.mansclothes.dto.response.OrderResponse;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderDetailProductReponse {
    Long wishListId;
    String productName;
    Long productDetailId;
    String sizeName;
    String colorName;
    Integer quantity;
    Integer price;
    String urlImg;
}
