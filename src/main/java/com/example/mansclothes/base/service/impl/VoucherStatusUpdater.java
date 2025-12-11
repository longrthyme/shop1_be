package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Voucher;
import com.example.mansclothes.base.repo.VoucherRepo;
import com.example.mansclothes.constant.VoucherConst;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class VoucherStatusUpdater {

    @Autowired
    private VoucherRepo voucherRepository;

    // Tác vụ sẽ chạy mỗi ngày một lần (hoặc theo tần suất bạn muốn)
    @Scheduled(cron = "0 * * * * ?")
    public void updateVoucherStatus() {
        List<Voucher> vouchers = voucherRepository.findAll();
        for (Voucher voucher : vouchers) {
            // Kiểm tra nếu ngày bắt đầu của voucher đã đến
            if (voucher.getStartDate().before(new Date()) &&
                    voucher.getStatus().equals(VoucherConst.STATUS_TT)) {
                voucher.setStatus(VoucherConst.STATUS_ACTIVE); // Cập nhật trạng thái thành ACTIVE
                voucherRepository.save(voucher); // Lưu lại thay đổi
            }
        }
    }
}
