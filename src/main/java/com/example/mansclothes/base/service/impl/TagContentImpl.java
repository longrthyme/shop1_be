package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.base.entity.TagContent;
import com.example.mansclothes.base.repo.TagRepo;
import com.example.mansclothes.base.service.TagService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.TagContentRequest;
import com.example.mansclothes.mapper.TagMapper;
import com.example.mansclothes.sort.ColorSortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import static com.example.mansclothes.sort.CategorySortType.*;
import static com.example.mansclothes.sort.CategorySortType.CREATED_AT_DESC;

@Service
public class TagContentImpl implements TagService {
    @Autowired
TagRepo tagRepo;
    @Override
    public void add(TagContentRequest tagContentRequest) {
     if (tagRepo.existsByName(tagContentRequest.getName())) {
         throw new IllegalArgumentException("Name already exists");
     }
        tagRepo.save(TagMapper.MapEntity(tagContentRequest));
    }

    @Override
    public void update(Long id, TagContentRequest tagContentRequest) {
        TagContent tagContent = tagRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Khong tim thay",0));
        tagContent.setTagContent(tagContentRequest.getTagContent());
        tagContent.setName(tagContentRequest.getName());
        tagContent.setIsDeleted(tagContentRequest.getIsDeleted());
        tagRepo.save(tagContent);

    }

    @Override
    public void delete(Long id) {
       TagContent tagContent = tagRepo.findById(id).orElseThrow((() -> new EmptyResultDataAccessException("Khong tim thay",0)));
       tagContent.setIsDeleted(true);
       tagRepo.save(tagContent);
    }

    @Override
    public ResultResponse<?> getAllTags(int page, int size, String sortBy) {
        Sort sort = null;

        //Lấy kiểu sắp xếp từ ColorSortType
        ColorSortType type = ColorSortType.fromStringColor(sortBy);
        //test1
        //Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(NAME_ASC.getFieldName(), NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(NAME_DESC.getFieldName(), NAME_DESC.getSortType());
            case CREATED_AT_ASC -> sort = SortUtil.getSortOption(CREATED_AT_ASC.getFieldName(), CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC -> sort = SortUtil.getSortOption(CREATED_AT_DESC.getFieldName(), CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        //Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        //Truy vấn dữ liệu từ colorRepo
        Page<TagContent> query = tagRepo.findAll(pageable);

        //Trả về kết quả
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public ResultResponse<?> finbyId(Long id) {
        TagContent tagContent = tagRepo.findById(id).orElseThrow((() -> new EmptyResultDataAccessException("Khong tim thay",0)));

        return new ResultResponse<>(tagContent, 0L);
    }
}
