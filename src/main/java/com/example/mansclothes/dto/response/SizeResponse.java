package com.example.mansclothes.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SizeResponse {
    private Long id;
    private String name;
    private int status ;
    private String description;
}
