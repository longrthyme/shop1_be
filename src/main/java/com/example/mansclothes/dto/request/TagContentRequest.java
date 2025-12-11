package com.example.mansclothes.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class TagContentRequest {
    private String name;
    private String tagContent;
    private Boolean isDeleted;
}
