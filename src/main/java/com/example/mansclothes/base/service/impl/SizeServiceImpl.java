package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.base.entity.Size;
import com.example.mansclothes.base.repo.SizeRepo;
import com.example.mansclothes.base.service.SizeService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;
import com.example.mansclothes.dto.request.SizeRequest;
import com.example.mansclothes.dto.response.SizeResponse;
import com.example.mansclothes.mapper.SizeMapper;
import com.example.mansclothes.utils.PageAbleUtils;
import jakarta.transaction.Transactional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SizeServiceImpl implements SizeService { // Triển khai interface SizeService
    private final SizeRepo sizeRepository;
    private void isValidName(String name) {
        if (!name.matches("^[a-zA-Z0-9 ]+$")) {
            throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt");
        }
//        if (sizeRepository.existsByName(name)) {
//            throw new IllegalArgumentException("Tên đã tồn tại trong hệ thống");
//        }
    }
    // Inject repository
    public SizeServiceImpl(SizeRepo sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    @Override
//    public SizeResponse add(SizeRequest sizeRequest) {
//
//        Size size = SizeMapper.mapRequestToSize(sizeRequest);
//
//        Size savedSize = sizeRepository.save(size);
//
//        return SizeMapper.mapEntityToResponse(savedSize);
//    }
    public SizeResponse add(SizeRequest sizeRequest) {
        // Kiểm tra tên có chứa ký tự đặc biệt hay không
        if (!sizeRequest.getName().matches("^[a-zA-Z0-9\\s]+$")) {
            throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt.");
        }

        // Kiểm tra tên có bị trùng hay không
        boolean isDuplicate = sizeRepository.existsByName(sizeRequest.getName());
        if (isDuplicate) {
            throw new IllegalArgumentException("Tên đã tồn tại trong hệ thống.");
        }

        // Mapping request thành entity
        Size size = SizeMapper.mapRequestToSize(sizeRequest);

        // Lưu vào cơ sở dữ liệu
        Size savedSize = sizeRepository.save(size);

        // Trả về response
        return SizeMapper.mapEntityToResponse(savedSize);
    }


    @Override
    public ResultResponse<?> getAllSize(int page, int size, String sortBy) {
        Sort sort = null;
        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);
        Page<Size> a = sizeRepository.findAll(pageable);
        return new ResultResponse<>(a.getContent(), a.getTotalElements());
    }

    @Transactional
    @Override
    public void updateSize(Long id, SizeRequest sRequest   ) {
        isValidName(sRequest.getName());
        Size a = sizeRepository.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("dữ liệu ko tồn tại", 0));

        boolean nameExists = sizeRepository.existsByNameAndIdNot(sRequest.getName(), id);
        if (nameExists) {
            throw new IllegalArgumentException("Tên đã tồn tại trong hệ thống");
        }

        a.setName(sRequest.getName());
        a.setDescription(sRequest.getDescription());
        a.setStatus(sRequest.getStatus());
        a.setIsDeleted(sRequest.getIsDeleted());
        sizeRepository.save(a);
    }

    @Override
    public void deleteSize(Long id) {
        Size b = sizeRepository.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("dữ liệu ko tồn tại", 0));
        sizeRepository.delete(b);
    }


}
