package com.example.mansclothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SizeRequest {
    private Long id;
    @NotBlank(message = "Khong duoc de trong")
    private String name;
    private int status ;
    private String description;
    private Boolean isDeleted;
}
