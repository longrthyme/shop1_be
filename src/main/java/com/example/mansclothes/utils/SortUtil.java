package com.example.mansclothes.utils;

import com.example.mansclothes.sort.SortType;
import org.springframework.data.domain.Sort;

public class SortUtil {
    public static Sort getSortOption(String fieldName, SortType sortType) {
        if (sortType.equals(SortType.ASC)) {
            return Sort.by(Sort.Direction.ASC, fieldName);
        } else if (sortType.equals(SortType.DESC)) {
            return Sort.by(Sort.Direction.DESC, fieldName);
        } else {
            throw new IllegalArgumentException("Lỗi SortUtil");
        }
    }
}
