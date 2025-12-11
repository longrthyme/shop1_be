package com.example.mansclothes.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Objects;

public class PageAbleUtils {
    public static Pageable getPageable(int page, int limit, Sort sort) {
        if (page < 0) {
            page = 0;
        } else {
            page = page - 1;
        }
        if (limit < 0) limit = 10;
        if (Objects.equals(sort, null)) {
            return PageRequest.of(page, limit,Sort.Direction.DESC,"updateAt");
        } else {
            return PageRequest.of(page, limit, sort);
        }
    }
}
