package com.example.mansclothes.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PageInfo<T> {
    private T result;
    private Long totalItem;
    private Integer totalPages;
    private Integer page;
    private Integer size;

    // Constructor giúp tạo đối tượng ResultResponse từ các tham số
    public PageInfo(T result, long totalItem, int totalPages, int page, int size) {
        this.result = result;
        this.totalItem = totalItem;
        this.totalPages = totalPages;
        this.page = page;
        this.size = size;
    }
}
