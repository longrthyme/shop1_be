package com.example.mansclothes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
// tạo colorReponse(đầu ra của color)
public class ColorReponse extends BaseReponse{
    private String name;
    private String code;
    private int status ;
}
