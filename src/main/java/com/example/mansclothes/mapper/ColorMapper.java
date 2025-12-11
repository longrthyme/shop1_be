package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.dto.request.ColorRequest;

//tạo colorMapper
public class ColorMapper {
    //map colorRequest(đầu vào) với color(entity)
    public static Color mapRequestToEntity(ColorRequest colorRequest){
        //tạo 1 color(entity) mới
        Color color = new Color();

        //đặt tên,mã của color(entity) với tên,mã của colorRequest được nhập
        color.setName(colorRequest.getName());
        color.setCode(colorRequest.getCode());
        color.setIsDeleted(colorRequest.isDeleted());

        //trả về color(entity)
        return color;
    }
}
