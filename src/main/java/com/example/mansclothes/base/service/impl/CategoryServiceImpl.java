package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Category;
import com.example.mansclothes.base.repo.CategoryRepo;
import com.example.mansclothes.base.service.CategoryService;
import com.example.mansclothes.constant.CategoryConst;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.CategoryRequest;
import com.example.mansclothes.mapper.CategoryMapper;
import com.example.mansclothes.sort.CategorySortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static com.example.mansclothes.sort.CategorySortType.*;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepo categoryRepo;

    @Transactional
    @Override
    public void addCategory(CategoryRequest request) {
        isValidType(request.getType());
        isValidName(request.getName());
        categoryRepo.save(CategoryMapper.mapReqToEntity(request));
    }

    @Transactional
    @Override
    public void updateCategory(Long id, CategoryRequest request) {
        isValidType(request.getType());
        Category exist = categoryRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Thể loại bạn muốn chỉnh sửa đã không tồn tại. Vui lòng cập nhật dữ liệu mới nhất!!", 0));
        if(!Objects.equals(exist.getName(), request.getName())) {
            isValidName(request.getName());
        }
        exist.setName(request.getName());
        exist.setDescription(request.getDescription());
        exist.setType(request.getType());
        exist.setStatus(request.getStatus());
        exist.setIsDeleted(request.isDeleted());
        categoryRepo.save(exist);
    }

    @Transactional
    @Override
    public void deleteCategory(Long id) {
        Category exist = categoryRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Thể loại bạn muốn đã không tồn tại. Vui lòng cập nhật dữ liệu mới nhất!!", 0));
        int isExist = categoryRepo.existsProductByCategory(id);
        if (isExist == 0) {
            categoryRepo.deleteById(id);
        } else {
            exist.setIsDeleted(true);
            categoryRepo.save(exist);
        }
    }

    @Override
    public ResultResponse<?> getAllCategory(int page, int size, String sortBy) {

        Sort sort = null;

        CategorySortType type = fromString(sortBy);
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
        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);
        Page<Category> query = categoryRepo.findAll(pageable);
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public ResultResponse<?> findCategoryById(Long id) {
        Category category = categoryRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Category not found, Please Try again", 0));
        return new ResultResponse<>(category, 0L);
    }

    private void isValidType(String type) {
        if (!(CategoryConst.QUAN_TYPE.equals(type) || CategoryConst.AO_TYPE.equals(type))) {
            throw new IllegalArgumentException("Type phải có dạng: '" + CategoryConst.QUAN_TYPE + "' hoặc '" + CategoryConst.AO_TYPE + "'");
        }
    }

    private void isValidName(String name) {
        Boolean existName = categoryRepo.existsByName(name);
        if(Boolean.TRUE.equals(existName)) {
            throw new IllegalArgumentException("Tên của thể loại đã tồn tại. Vui lòng đặt tên khác!!");
        }
    }
}
