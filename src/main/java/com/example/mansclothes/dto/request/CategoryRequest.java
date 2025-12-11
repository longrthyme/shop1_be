package com.example.mansclothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;


@Getter
@Setter
@AllArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "Không được để trống tên")
    private String name;
    private String description;
    private String type;
    private int status;
    private boolean isDeleted;
}
