package com.example.mansclothes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CheckpaymentRes {

    private Boolean isSuccess;

    private String message;
}
