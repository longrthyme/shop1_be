package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Size;
import com.example.mansclothes.dto.request.SizeRequest;
import com.example.mansclothes.dto.response.SizeResponse;

public class SizeMapper {
    public static Size mapRequestToSize(SizeRequest request) {
        Size size = new Size();
        size.setName(request.getName());
        size.setDescription(request.getDescription());
        size.setStatus(request.getStatus());
        return size;
    }


    public static SizeResponse mapEntityToResponse(Size size) {
        SizeResponse response = new SizeResponse();
        response.setId(size.getId());
        response.setName(size.getName());
        size.setStatus(response.getStatus());
        response.setDescription(size.getDescription());
        return response;
    }
}
