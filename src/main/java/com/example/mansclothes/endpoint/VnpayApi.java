package com.example.mansclothes.endpoint;


import com.example.mansclothes.base.entity.HistoryPay;
import com.example.mansclothes.base.repo.HistoryPayRepo;
import com.example.mansclothes.dto.request.PaymentChecker;
import com.example.mansclothes.dto.response.CheckpaymentRes;
import com.example.mansclothes.vnpay.VNPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/v1/user/vnpay")
@CrossOrigin
public class VnpayApi {

    @Autowired
    private VNPayService vnPayService;

    @Autowired
    private HistoryPayRepo historyPayRepo;

    @PostMapping("/urlpayment")
    public String getUrlPayment(@RequestParam Double totalAmount){
        String orderId = String.valueOf(System.currentTimeMillis());
        String vnpayUrl = vnPayService.createOrder(totalAmount.intValue(), orderId, "http://localhost:3000/user/checkpayment");
        return vnpayUrl;
    }

    @PostMapping("/urlpayment-admin")
    public String getUrlPaymentAdmin(@RequestParam Double totalAmount){
        String orderId = String.valueOf(System.currentTimeMillis());
        String vnpayUrl = vnPayService.createOrder(totalAmount.intValue(), orderId, "http://localhost:3000/admin/checkpayment");
        return vnpayUrl;
    }

    @PostMapping("/check-payment")
    public CheckpaymentRes checkPayment(@RequestBody PaymentChecker paymentChecker){
        int check = vnPayService.orderReturnByUrl(paymentChecker.getUrlPayment());
        if(check != 1){
            return new CheckpaymentRes(false, "Thanh toán thất bại");
        }
        if(historyPayRepo.findByVnpOrderInfo(paymentChecker.getVnpOrderInfo()).isPresent()){
            return new CheckpaymentRes(false, "Đơn hàng đã được thanh toán");
        }
        HistoryPay historyPay = new HistoryPay();
        historyPay.setCreatedDate(LocalDateTime.now());
        historyPay.setVnpOrderInfo(paymentChecker.getVnpOrderInfo());
        historyPay.setTotalAmount(paymentChecker.getTotalAmount());
        historyPayRepo.save(historyPay);
        return new CheckpaymentRes(true, "Thanh toán thành công");
    }


}

