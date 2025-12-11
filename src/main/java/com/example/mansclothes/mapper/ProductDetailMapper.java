package com.example.mansclothes.mapper;

import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.base.entity.Product;
import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.base.entity.Size;
import com.example.mansclothes.dto.request.ColorRequest;
import com.example.mansclothes.dto.request.ProductDetailRequets;
import com.example.mansclothes.dto.response.ProductDetailReponse;
import com.example.mansclothes.dto.response.ProductReponse;

public class ProductDetailMapper {
    //map colorRequest(đầu vào) với color(entity)
    public static ProductDetail mapRequestToEntity(ProductDetailRequets productDetailRequets, Product product) {
        ProductDetail productDetail = new ProductDetail();

        // Khởi tạo Size và Color và Product
        Size size = new Size();
        size.setId(productDetailRequets.getSizeId());

        Color color = new Color();
        color.setId(productDetailRequets.getColorId());

        // Thiết lập size, color, Product và các trường khác
        productDetail.setSize(size);
        productDetail.setColor(color);
        productDetail.setProduct(product); // Gán Product cho ProductDetail
        productDetail.setQuantity(productDetailRequets.getQuantity());
        productDetail.setPrice(productDetailRequets.getPrice());
        productDetail.setInputPrice(productDetailRequets.getInputPrice());
        productDetail.setImage(productDetailRequets.getImage());
        productDetail.setIsDeleted(productDetailRequets.isDeleted());

        return productDetail;
    }


    public static ProductDetailReponse toDTO(ProductDetail productDetail) {
        ProductDetailReponse dto = new ProductDetailReponse();
        dto.setId(productDetail.getId());
        dto.setProductId(productDetail.getProduct().getId()); // Lấy productId từ đối tượng Product
        dto.setPrice(productDetail.getPrice());
        dto.setInputPrice(productDetail.getInputPrice());
        dto.setSize(productDetail.getSize()); // Giả sử có SizeMapper
        dto.setColor(productDetail.getColor()); // Giả sử có ColorMapper
        dto.setQuantity(productDetail.getQuantity());
        dto.setImage(productDetail.getImage());
        dto.setIsDeleted(productDetail.getIsDeleted());
        dto.setCreateAt(productDetail.getCreateAt());
        dto.setUpdateAt(productDetail.getUpdateAt());
        dto.setCreateBy(productDetail.getCreatedBy());
        dto.setUpdatedBy(productDetail.getUpdatedBy());
        return dto;
    }

    public static ProductDetailReponse toDTO2(ProductDetail productDetail) {
        ProductDetailReponse dto = new ProductDetailReponse();
        dto.setId(productDetail.getId());
        dto.setProductId(productDetail.getProduct().getId()); // Lấy productId từ đối tượng Product
        dto.setProductName(productDetail.getProduct().getName()); // Lấy productId từ đối tượng Product
        dto.setProductType(productDetail.getProduct().getCategory().getName());
        dto.setSize(productDetail.getSize()); // Giả sử có SizeMapper
        dto.setColor(productDetail.getColor()); // Giả sử có ColorMapper
        dto.setBrandName(productDetail.getProduct().getBrand().getName());
        dto.setMaterialName(productDetail.getProduct().getMaterial().getName());
        dto.setQuantity(productDetail.getQuantity());
        dto.setImage(productDetail.getImage());
        dto.setIsDeleted(productDetail.getIsDeleted());
        dto.setCreateAt(productDetail.getCreateAt());
        dto.setUpdateAt(productDetail.getUpdateAt());
        dto.setCreateBy(productDetail.getCreatedBy());
        dto.setUpdatedBy(productDetail.getUpdatedBy());
        return dto;
    }
}
