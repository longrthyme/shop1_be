package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.Voucher;
import com.example.mansclothes.base.repo.VoucherRepo;
import com.example.mansclothes.dto.PageInfo;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.VoucherRequests;

import java.util.List;

public interface VoucherService {
     void add(VoucherRequests voucher);
     PageInfo<?> getAResultResponse(int page, int size, String sortBy);
     void delete(long id);
     void update(long id,VoucherRequests voucher);
     ResultResponse<?> getVoucherResponse(long id);
      List<Voucher> getAllUserVouchers();
}
