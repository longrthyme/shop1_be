package com.example.mansclothes.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProductRequestWrapper {
    ProductRequets productRequets;
    List<ProductDetailRequets> productDetailRequetsList;
}
