package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.base.repo.MaterialRepo;
import com.example.mansclothes.base.service.MaterialService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.MaterialRequest;
import com.example.mansclothes.mapper.MaterialMapper;
import com.example.mansclothes.sort.ColorSortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import static com.example.mansclothes.sort.CategorySortType.*;
import static com.example.mansclothes.sort.CategorySortType.CREATED_AT_DESC;

@Service
public class MaterialServiceImpl implements MaterialService {
    @Autowired
    MaterialRepo meterialRepo;

    private void isValidName(String name) {
        if (meterialRepo.existsByName(name)) {
            throw new IllegalArgumentException("Tên đã tồn tại trong hệ thống");
        }
    }

    @Override
    public void addMaterial(MaterialRequest material) {
        if (meterialRepo.existsByName(material.getName())) {
            throw new IllegalArgumentException("Ten da ton tai");
        }
        meterialRepo.save(MaterialMapper.mapEntity(material));
    }

    @Override
    public ResultResponse<?> finbyid(Long id) {
        Material material = meterialRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy ", 0));
        return new ResultResponse<>(material, 0L);
    }

    @Override
    public ResultResponse<?> getallResultResponse(int page, int size, String sortBy) {
        //tạo sort rỗng
        Sort sort = null;

        //Lấy kiểu sắp xếp từ ColorSortType
        ColorSortType type = ColorSortType.fromStringColor(sortBy);
        //test1
        //Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(NAME_ASC.getFieldName(), NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(NAME_DESC.getFieldName(), NAME_DESC.getSortType());
            case CREATED_AT_ASC ->
                    sort = SortUtil.getSortOption(CREATED_AT_ASC.getFieldName(), CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC ->
                    sort = SortUtil.getSortOption(CREATED_AT_DESC.getFieldName(), CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        //Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        //Truy vấn dữ liệu từ colorRepo
        Page<Material> query = meterialRepo.findAll(pageable);

        //Trả về kết quả
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public void updateMaterial(Long id, MaterialRequest material) {

        if (meterialRepo.existsByNameAndIdNot(material.getName(), id)) {
            throw new IllegalArgumentException("Tên đã tồn tại trong hệ thống");
        }

        Material m = meterialRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("Chất liệu không tồn tại", 0));

        m.setName(material.getName());
        m.setDescription(material.getDescription());
        m.setStatus(material.getStatus());
        meterialRepo.save(m);
    }

    @Override
    public void deleteMaterial(Long id) {
        Material material = meterialRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Màu không tồn tại", 0));
        material.setStatus(1);
        meterialRepo.save(material);
    }
}
