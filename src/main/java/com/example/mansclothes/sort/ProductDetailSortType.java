package com.example.mansclothes.sort;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ProductDetailSortType {
    CREATED_AT_ASC("createdAt", SortType.ASC),
    CREATED_AT_DESC("createdAt", SortType.DESC);

    final String fieldName;
    final SortType sortType;

    /**
     * từ chuỗi "sortBy" -> type CategorySortType
     */

    public static com.example.mansclothes.sort.ProductDetailSortType fromStringColor(String sortBy) {
        for (ProductDetailSortType sort : ProductDetailSortType.values()) {
            if (sort.name().equalsIgnoreCase(sortBy)) {
                return sort;
            }
        }
        return null;
    }
}
