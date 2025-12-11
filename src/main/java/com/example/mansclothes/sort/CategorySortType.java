package com.example.mansclothes.sort;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CategorySortType {
    NAME_ASC("name", SortType.ASC),
    NAME_DESC("name", SortType.DESC),
    CREATED_AT_ASC("createAt", SortType.ASC),
    CREATED_AT_DESC("createAt", SortType.DESC);

    final String fieldName;
    final SortType sortType;

    /**
     * từ chuỗi "sortBy" -> type CategorySortType
     */
    public static CategorySortType fromString(String sortBy) {
        for (CategorySortType sort : CategorySortType.values()) {
            if (sort.name().equalsIgnoreCase(sortBy)) {
                return sort;
            }
        }
        return null;
    }
}
