package com.example.mansclothes.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentChecker {

    private String urlPayment;

    private String vnpOrderInfo;

    private Double totalAmount;
}