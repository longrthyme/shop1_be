package com.example.mansclothes.sort;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PDHistorySortType {
    NAME_ASC("name", SortType.ASC),
    NAME_DESC("name", SortType.DESC),
    CREATED_AT_ASC("createdAt", SortType.ASC),
    CREATED_AT_DESC("createdAt", SortType.DESC);

    final String fieldName;
    final SortType sortType;

    /**
     * từ chuỗi "sortBy" -> type CategorySortType
     */

    public static com.example.mansclothes.sort.PDHistorySortType fromPDHistorySortType(String sortBy) {
        for (PDHistorySortType sort : PDHistorySortType.values()) {
            if (sort.name().equalsIgnoreCase(sortBy)) {
                return sort;
            }
        }
        return null;
    }
}
