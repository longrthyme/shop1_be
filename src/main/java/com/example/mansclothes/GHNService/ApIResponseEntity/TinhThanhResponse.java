package com.example.mansclothes.GHNService.ApIResponseEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TinhThanhResponse {
    @JsonProperty("ProvinceID")
    private Integer provinceID;
    @JsonProperty("ProvinceName")
    private String provinceName;
}
