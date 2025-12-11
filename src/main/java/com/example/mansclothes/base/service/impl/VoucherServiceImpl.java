package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Voucher;
import com.example.mansclothes.base.repo.VoucherRepo;
import com.example.mansclothes.base.service.VoucherService;
import com.example.mansclothes.constant.VoucherConst;
import com.example.mansclothes.dto.PageInfo;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.VoucherRequests;
import com.example.mansclothes.mapper.VoucherMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {
    @Autowired
    private VoucherRepo voucherRepo;



    @Transactional
    @Override
    public void add(VoucherRequests requests) {
        isValidName(requests.getName());
        isValidType(requests.getType());

        Voucher voucher = VoucherMapper.MapperEntity(requests);
        Date currentDate = new Date();
        if (voucher.getStartDate() != null && voucher.getEndDate() != null) {
            if (voucher.getStartDate().after(currentDate)) {
                voucher.setStatus("Upcoming");
            } else {
                voucher.setStatus("ACTIVE");
            }
        } else {
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không hợp lệ!");
        }
        voucherRepo.save(voucher);

    }
    @Transactional
    @Override
    public PageInfo<List<Voucher>> getAResultResponse(int page, int size, String sortBy) {
        // Khởi tạo sort mặc định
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
        Pageable pageable = PageRequest.of(page - 1, size, sort); // Trang bắt đầu từ 0 (page - 1)

        // Thực hiện truy vấn phân trang

        Page<Voucher> query = voucherRepo.findAll(pageable);


        // Tính toán thông tin phân trang
        long totalItem = query.getTotalElements();
        int totalPages = query.getTotalPages();

        // Tạo ResultResponse trả về với dữ liệu và thông tin phân trang
        return new PageInfo<>(
                query.getContent(),  // Dữ liệu (danh sách Voucher)
                totalItem,           // Tổng số phần tử
                totalPages,          // Tổng số trang
                page,                // Trang hiện tại
                size                 // Số phần tử mỗi trang
        );
    }



//    @Override
//    public ResultResponse getAResultResponse(int page, int size, String sortBy) {
//        // Khởi tạo sort mặc định
//        Sort sort = Sort.by(Sort.Order.asc("status")); // Hoặc xử lý sortBy từ input
//        Pageable pageable = PageRequest.of(page - 1, size, sort);
//
//        // Thực hiện truy vấn phân trang
//        Page<Voucher> query = voucherRepo.findAll(pageable);
//
//        // Tạo thông tin phân trang
//        PageInfo pageInfo = new PageInfo(query.getTotalElements(), query.getTotalPages(), page, size);
//
//        // Trả về một Map kết hợp với dữ liệu và thông tin phân trang
//        Map<String, Object> response = new HashMap<>();
//        response.put("result", query.getContent());
//        response.put("pagination", pageInfo);
//
//        return new ResultResponse<>(response);
//    }



    @Transactional
    @Override
    public void delete(long id) {
        Optional<Voucher> optionalVoucher = voucherRepo.findById(id);
        if (optionalVoucher.isPresent()) {
            Voucher voucher = optionalVoucher.get();
            voucher.setStatus(VoucherConst.STATUS_INACTIVE); // Đặt trạng thái thành inactive
            voucherRepo.save(voucher); // Cập nhật voucher trong cơ sở dữ liệu
        } else {
            throw new EntityNotFoundException("Voucher not found");
        }

    }


    @Transactional
    @Override
    public void update(long id, VoucherRequests requests) {
        Voucher voucher = voucherRepo.findById(id).orElseThrow(() ->
                new EmptyResultDataAccessException("Voucher không tồn tại", 0)
        );

        System.out.println("Voucher status " + voucher.getStatus());

        switch (voucher.getStatus()) {
            case VoucherConst.STATUS_ACTIVE:
                if (!requests.getStatus().equals(VoucherConst.STATUS_INACTIVE)) {
                    throw new IllegalArgumentException("Voucher đang hoạt động. Bạn chỉ có thể chuyển sang ngừng hoạt động.");
                }
                voucher.setStatus(requests.getStatus());
                break;

            case VoucherConst.STATUS_TT:

                updateUpcomingVoucher(voucher, requests);
                voucher.setCode(requests.getCode());
                voucher.setStatus(requests.getStatus());
                break;


            case VoucherConst.STATUS_INACTIVE:
                updateUpcomingVoucher(voucher, requests);
                voucher.setStatus(requests.getStatus());
                break;

            case VoucherConst.STATUS_OUT_OF_STOCK:
                throw new IllegalArgumentException("Voucher đã hết lượt sử dụng, không thể sửa.");

            default:
                throw new IllegalArgumentException("Trạng thái voucher không hợp lệ.");
        }

        voucherRepo.save(voucher);
    }

    private void updateUpcomingVoucher(Voucher voucher, VoucherRequests requests) {
        voucher.setMinTotal(requests.getMinTotal());
        voucher.setMaxUsage(requests.getMaxUsage());
        voucher.setDiscount(requests.getDiscount());
        voucher.setName(requests.getName());
        voucher.setStartDate(requests.getStartDate());
        voucher.setEndDate(requests.getEndDate());
        voucher.setDescription(requests.getDescription());
    }



    @Transactional
    @Override
    public ResultResponse<?> getVoucherResponse(long id) {
       Voucher voucher = voucherRepo.findById(id).orElseThrow(()-> new EmptyResultDataAccessException(" not found, Please Try again", 0));
       return new ResultResponse<>(voucher,0L);
    }

    @Override
    public List<Voucher> getAllUserVouchers() {
        return voucherRepo.findAll();
    }

    private void isValidType(String type) {
        if (!(VoucherConst.TYPE_FIXED.equals(type) || VoucherConst.TYPE_PERCENT.equals(type))) {
            throw new IllegalArgumentException("Type phải có dạng: '" + VoucherConst.TYPE_FIXED+ "' hoặc '" + VoucherConst.TYPE_PERCENT + "'");
        }
    }

    private void isValidName(String name) {
        Boolean existName = voucherRepo.existsByName(name);
        if(Boolean.TRUE.equals(existName)) {
            throw new IllegalArgumentException("Tên của thể voucher đã tồn tại. Vui lòng đặt tên khác!!");
        }
    }
}
