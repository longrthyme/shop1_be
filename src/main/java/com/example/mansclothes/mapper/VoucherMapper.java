package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Voucher;
import com.example.mansclothes.dto.request.VoucherRequests;

public class VoucherMapper {

    public static Voucher MapperEntity(VoucherRequests voucherRequests) {
        Voucher voucher = new Voucher();
        voucher.setName(voucherRequests.getName());
        voucher.setDescription(voucherRequests.getDescription());
        voucher.setCode(voucherRequests.getCode());
        voucher.setType(voucherRequests.getType());
        voucher.setDiscount(voucherRequests.getDiscount());
        voucher.setEndDate(voucherRequests.getEndDate());
        voucher.setStartDate(voucherRequests.getStartDate());
        voucher.setMaxDiscount(voucherRequests.getMaxDiscount());
        voucher.setMaxUsage(voucherRequests.getMaxUsage());
        voucher.setMinTotal(voucherRequests.getMinTotal());
        return voucher;
    }
}
