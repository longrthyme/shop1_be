package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.repo.*;
import com.example.mansclothes.base.service.ProductWrapperService;
import com.example.mansclothes.dto.request.ProductDetailRequets;
import com.example.mansclothes.dto.request.ProductRequestWrapper;
import com.example.mansclothes.dto.request.ProductRequets;
import com.example.mansclothes.mapper.ProductDetailMapper;
import com.example.mansclothes.mapper.ProductMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductWrapperServiceImpl implements ProductWrapperService {
    private final ProductDetailRepo productDetailRepo;
    private final ProductRepo productRepo;
    private final BrandRepo brandRepo;
    private final CategoryRepo categoryRepo;
    private final SizeRepo sizeRepo;
    private final ColorRepo colorRepo;
    private final TagRepo tagRepo;
    private final MaterialRepo materialRepo;
    private final ProductDetailHistoryRepo productDetailHistoryRepo;
    private static final Logger log = LoggerFactory.getLogger(ProductWrapperServiceImpl.class);

    @Transactional
    @Override
    public void addOrUpdateProductWrapper(ProductRequestWrapper productWrapperRequest) {
        try {
            ProductRequets productRequets = productWrapperRequest.getProductRequets();

            // Kiểm tra xem sản phẩm đã tồn tại hay chưa
            Product existingProduct = productRepo.findByName(productRequets.getName());

            Product savedProduct;
            if (existingProduct == null) {
                log.info("Creating new product");

                if (productRequets.getBrandId() == null) {
                    throw new IllegalArgumentException("ID của thương hiệu không được null");
                }
                if (productRequets.getCategoryId() == null) {
                    throw new IllegalArgumentException("ID của danh mục không được null");
                }
                if (productRequets.getMaterialId() == null) {
                    throw new IllegalArgumentException("ID của chất liệu không được null");
                }
                if (productRequets.getTagIds() == null || productRequets.getTagIds().isEmpty()) {
                    productRequets.setTagIds(Collections.emptyList()); // Set default empty list if no tags are provided
                }

                // Lấy brand, category, material
                Brand brand = brandRepo.findById(productRequets.getBrandId())
                        .orElseThrow(() -> new EntityNotFoundException("Brand not found with ID: " + productRequets.getBrandId()));

                Category category = categoryRepo.findById(productRequets.getCategoryId())
                        .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + productRequets.getCategoryId()));

                Material material = materialRepo.findById(productRequets.getMaterialId())
                        .orElseThrow(() -> new EntityNotFoundException("Material not found with ID: " + productRequets.getMaterialId()));

                // Lấy danh sách các tag dựa vào tagIds nếu có
                List<TagContent> tags = productRequets.getTagIds() != null && !productRequets.getTagIds().isEmpty()
                        ? tagRepo.findAllById(productRequets.getTagIds())
                        : new ArrayList<>();  // Provide an empty list if no tags

                // Ánh xạ và lưu sản phẩm mới
                savedProduct = ProductMapper.MapperProductEntity(productRequets, brand, category, tags, material);
                savedProduct = productRepo.save(savedProduct);
            } else {
                savedProduct = existingProduct;
            }

            log.info("Saving product details");

            // Lưu các chi tiết sản phẩm
            for (ProductDetailRequets detailRequest : productWrapperRequest.getProductDetailRequetsList()) {
                Size size = sizeRepo.findById(detailRequest.getSizeId())
                        .orElseThrow(() -> new IllegalArgumentException("Size không tồn tại"));
                Color color = colorRepo.findById(detailRequest.getColorId())
                        .orElseThrow(() -> new IllegalArgumentException("Color không tồn tại"));

                ProductDetail existingProductDetail = productDetailRepo.findBySizeAndColorAndProduct(size, color, savedProduct);
                if (existingProductDetail == null) {
                    ProductDetail productDetail = ProductDetailMapper.mapRequestToEntity(detailRequest, savedProduct);
                    productDetail.setSize(size);
                    productDetail.setColor(color);
                    productDetail.setImage(detailRequest.getImage());

                    ProductDetailHistory productDetailHistory = new ProductDetailHistory(productDetail,detailRequest.getQuantity(),detailRequest.getInputPrice(),detailRequest.getPrice(),savedProduct.getCreateAt());
                    productDetailRepo.save(productDetail);
                    productDetailHistoryRepo.save(productDetailHistory);
                }else {
                    throw new Exception("Sản phẩm đã tồn tại");
                }
            }

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            log.error("Lỗi trong quá trình lưu sản phẩm: ", e);
            throw new RuntimeException("Lỗi khi lưu sản phẩm: " + e.getMessage());
        }
    }


    private void isValidInput(Long sizeId,Long colorId,Integer quantity,String image) {
        // Kiểm tra sizeId, colorId, productId phải là số dương
        if (sizeId == null || sizeId < 0) {
            throw new IllegalArgumentException("Size ID không được âm và phải là số hợp lệ.");
        }
        if (colorId == null || colorId < 0) {
            throw new IllegalArgumentException("Color ID không được âm và phải là số hợp lệ.");
        }
        // Kiểm tra quantity phải là số dương
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Số lượng không được âm và phải là số hợp lệ.");
        }

        // Kiểm tra tên image không chứa ký tự đặc biệt (nếu bạn muốn kiểm tra đường dẫn)
        if (image == null) {
            throw new IllegalArgumentException("Đường dẫn hình ảnh còn trống");
        }
    }
}
