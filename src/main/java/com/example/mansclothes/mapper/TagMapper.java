package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.TagContent;
import com.example.mansclothes.dto.request.TagContentRequest;

public class TagMapper {
    public static TagContent MapEntity(TagContentRequest tagContentRequest) {
        TagContent tagContent = new TagContent();
        tagContent.setName(tagContentRequest.getName());
        tagContent.setTagContent(tagContentRequest.getTagContent());
        return tagContent;
    }
}
