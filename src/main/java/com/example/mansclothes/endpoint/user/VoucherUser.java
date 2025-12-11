package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.entity.Voucher;
import com.example.mansclothes.base.repo.VoucherRepo;
import com.example.mansclothes.base.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/v1/user/voucher")
@CrossOrigin
public class VoucherUser {
private final VoucherService voucherService;

    @Autowired
    private VoucherRepo voucherRepo;

    public VoucherUser(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping("/all")
    public List<Voucher> getVouchers() {
        return voucherService.getAllUserVouchers();
    }

    @GetMapping("/available")
    public List<Voucher> getVouchersAva(@RequestParam Integer amount) {
        return voucherRepo.findAvailableVouchers(amount, new Date(System.currentTimeMillis()), "ACTIVE");
    }
}
