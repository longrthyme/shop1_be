package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ColorRequest;
import jakarta.transaction.Transactional;

//tạo colorService(chứa các chức năng chính của của color)
public interface ColorService {
    //thêm màu mới
    @Transactional
    void addColor(ColorRequest request);

    @Transactional
    void updateColor(Long id, ColorRequest request);

    @Transactional
    void deleteColor(Long id);

    //hiển thị theo trang sắp xếp theo thứ tự
    ResultResponse<?> getAllColor(int page, int size, String sortBy);

    ResultResponse<?> findColorById(Long id);
}
