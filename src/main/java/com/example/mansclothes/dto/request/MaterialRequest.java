package com.example.mansclothes.dto.request;

import jakarta.persistence.PrePersist;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class MaterialRequest {
    @NotBlank(message = "name isn`t null")
    private String name;
    private String description;
    private boolean isDeleted;
    private int status;

}
