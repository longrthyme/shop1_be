package com.example.mansclothes.sort;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VoucherSortType {
    NAME_ASC("name", SortType.ASC),
    NAME_DESC("name", SortType.DESC),
    START_AT_ASC("startDate", SortType.ASC),
    START_AT_DESC("startDate", SortType.DESC),
    EXPIRATION_ASC("endDate", SortType.ASC), // Thêm loại sắp xếp theo ngày hết hạn
    EXPIRATION_DESC("endDate", SortType.DESC);
    final String fieldName;
    final SortType sortType;

    /**
     * từ chuỗi "sortBy" -> type CategorySortType
     */
    public static VoucherSortType fromString(String sortBy) {
        for (VoucherSortType sort : VoucherSortType.values()) {
            if (sort.name().equalsIgnoreCase(sortBy)) {
                return sort;
            }
        }
        return null;
    }
}
