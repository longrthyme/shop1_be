package com.example.mansclothes.base.service.impl;


import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.base.service.BrandService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;
import com.example.mansclothes.utils.PageAbleUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.example.mansclothes.mapper.BrandMapper;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.example.mansclothes.base.repo.BrandRepo;

@Service
@RequiredArgsConstructor
public class BrandServicelmpl implements BrandService {
    private final BrandRepo repo;

    private void isValidName(String name) {
        if (!name.matches("^[a-zA-Z0-9 ]+$")) {
            throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt");
        }
    }

@Override
public ResultResponse<?> getAllBrands(int page, int size, String sortBy) {
    // Kiểm tra sortBy và tạo Sort tương ứng
    Sort sort = null;
    if (sortBy != null) {
        switch (sortBy) {
            case "NAME_ASC":
                sort = Sort.by(Sort.Order.asc("name"));
                break;
            case "NAME_DESC":
                sort = Sort.by(Sort.Order.desc("name"));
                break;
            case "CREATED_AT_ASC":
                sort = Sort.by(Sort.Order.asc("createAt"));
                break;
            case "CREATED_AT_DESC":
                sort = Sort.by(Sort.Order.desc("createAt"));
                break;
            default:
                sort = Sort.by(Sort.Order.asc("name"));  // Mặc định sắp xếp theo tên
                break;
        }
    } else {
        sort = Sort.by(Sort.Order.asc("name"));  // Mặc định nếu không có sortBy
    }

    // Tạo Pageable với Sort và phân trang
    Pageable pageable = PageRequest.of(page - 1, size, sort);  // page - 1 vì Spring Pageable sử dụng chỉ số 0
    Page<Brand> pageResult = repo.findAll(pageable);

    return new ResultResponse<>(pageResult.getContent(), pageResult.getTotalElements());
}


    @Transactional
    @Override
    public void addBrand(BrandRequets brandRequets) {
        isValidName(brandRequets.getName());
        if (repo.existsByName(brandRequets.getName())) {
            throw new IllegalArgumentException("Tên thương hiệu đã tồn tại.");
        }
        repo.save(BrandMapper.MapperEntity(brandRequets));
    }


    @Transactional
    @Override
    public void updateBrand(Long id, BrandRequets brandRequets) {
            Brand brand = repo.findById(id)
                    .orElseThrow(() -> new EmptyResultDataAccessException("Dữ liệu không tồn tại", 0));

            if (!brandRequets.getName().matches("^[a-zA-Z0-9 ]+$")) {
                throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt.");
            }

            if (repo.existsByNameAndIdNot(brandRequets.getName(), id)) {
                throw new IllegalArgumentException("Tên thương hiệu đã tồn tại.");
            }

            brand.setName(brandRequets.getName());
            brand.setDescription(brandRequets.getDescription());
            brand.setIsDeleted(brandRequets.isDeleted());
            repo.save(brand);

        }


    @Override
    public void deleteBrand(Long id) {
        Brand b = repo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("dữ liệu ko tồn tại", 0));
        int c = repo.existsProductByBrand(id);
        if (c == 0) {
            repo.delete(b);
        } else {
            b.setIsDeleted(true);
            repo.save(b);
        }
    }


}
