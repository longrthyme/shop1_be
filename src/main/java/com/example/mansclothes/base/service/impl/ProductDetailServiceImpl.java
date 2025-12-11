package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.repo.*;
import com.example.mansclothes.base.service.ProductDetailService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductDetailRequets;
import com.example.mansclothes.dto.response.ProductDetailReponse;
import com.example.mansclothes.mapper.ProductDetailMapper;
import com.example.mansclothes.utils.PageAbleUtils;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductDetailServiceImpl implements ProductDetailService {
    private final ProductDetailRepo productDetailRepo;
    private final SizeRepo sizeRepo;
    private final ColorRepo colorRepo;
    private final ProductRepo productRepo;

    private void isValidInput(Long sizeId,Long colorId,Integer quantity,String image) {
        if (sizeId == null || sizeId < 0) {
            throw new IllegalArgumentException("Size ID không được âm và phải là số hợp lệ.");
        }
        if (colorId == null || colorId < 0) {
            throw new IllegalArgumentException("Color ID không được âm và phải là số hợp lệ.");
        }
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Số lượng không được âm và phải là số hợp lệ.");
        }
        if (image != null && !image.matches("^[a-zA-Z0-9/_:.+-]+$")) {
            throw new IllegalArgumentException("Đường dẫn hình ảnh không hợp lệ, không được chứa ký tự đặc biệt.");
        }
    }
    @Transactional
    @Override
    public void addProductDetail(ProductDetailRequets request) {
        try {
            isValidInput(request.getSizeId(), request.getColorId(), request.getQuantity(), request.getImage());
            Product product = productRepo.findById(request.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product không tồn tại"));
            Size size = sizeRepo.findById(request.getSizeId())
                    .orElseThrow(() -> new IllegalArgumentException("Size không tồn tại"));
            Color color = colorRepo.findById(request.getColorId())
                    .orElseThrow(() -> new IllegalArgumentException("Color không tồn tại"));
            ProductDetail exist = productDetailRepo.findBySizeAndColorAndProduct(size, color, product);
            if (exist != null) {
                throw new IllegalArgumentException("Chi tiết sản phẩm với size và màu này đã tồn tại");
            }
            ProductDetail productDetail = ProductDetailMapper.mapRequestToEntity(request, product);
            productDetail.setProduct(product);
            productDetail.setSize(size);
            productDetail.setColor(color);
            productDetailRepo.save(productDetail);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Đã xảy ra lỗi khi thêm chi tiết sản phẩm: " + e.getMessage());
        }
    }

    @Transactional
    @Override
    public void updateProductDetail(Long id, ProductDetailRequets request) {
        try {
            // Validate input
            isValidInput(request.getSizeId(), request.getColorId(), request.getQuantity(), request.getImage());

            // Kiểm tra xem size, color và product có tồn tại không
            Size size = sizeRepo.findById(request.getSizeId())
                    .orElseThrow(() -> new IllegalArgumentException("Size không tồn tại"));
            Color color = colorRepo.findById(request.getColorId())
                    .orElseThrow(() -> new IllegalArgumentException("Color không tồn tại"));

            // Tìm kiếm ProductDetail theo id
            ProductDetail isExist = productDetailRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Sản phẩm chi tiết này không tồn tại", 0));

            Product product = productRepo.findById(isExist.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product không tồn tại"));

            // Tìm kiếm ProductDetail dựa trên Size, Color, Product
            ProductDetail exist = productDetailRepo.findBySizeAndColorAndProduct(size, color,product);

            if (exist != null) {
                // Kiểm tra nếu isDeleted khác nhau hoặc quantity khác nhau
                if (!exist.getIsDeleted().equals(request.isDeleted()) || !exist.getQuantity().equals(request.getQuantity())  || !exist.getImage().equals(request.getImage())) {
                    // Cập nhật ProductDetail
                    exist.setQuantity(request.getQuantity());
                    exist.setIsDeleted(request.isDeleted());
                    exist.setImage(request.getImage());
                    exist.setInputPrice(request.getInputPrice());
                    exist.setPrice(request.getPrice());
                    productDetailRepo.save(exist);
                    return; // Kết thúc phương thức
                }

                // Nếu cả isDeleted và quantity đều giống nhau
                throw new IllegalArgumentException("Sản phẩm này đã tồn tại");
            }

            // Thực hiện việc lưu ProductDetail
            isExist.setPrice(request.getPrice());
            isExist.setInputPrice(request.getInputPrice());
            isExist.setSize(size);
            isExist.setColor(color);
            isExist.setIsDeleted(request.isDeleted());
            isExist.setImage(request.getImage());
            isExist.setQuantity(request.getQuantity());
            productDetailRepo.save(isExist);

        } catch (IllegalArgumentException e) {
            // Ném lỗi với thông báo rõ ràng
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            // Xử lý lỗi chung
            throw new RuntimeException("Đã xảy ra lỗi khi thêm chi tiết sản phẩm: " + e.getMessage());
        }
    }

    @Transactional
    @Override
    public void deleteProductDetail(Long id) {
        // Tìm kiếm ProductDetail theo id
        ProductDetail isExist = productDetailRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Sản phẩm chi tiết này không tồn tại", 0));
        isExist.setIsDeleted(true);
        productDetailRepo.save(isExist);
    }

    @Override
    public ResultResponse<?> getProductDetailByProductId(Long productId, int page, int size, String sortBy) {
        // tạo sort rỗng
        Sort sort = null;

        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        Page<ProductDetail> query;

        // Kiểm tra nếu productId không null thì tìm theo productId, nếu không thì lấy tất cả
        if (productId != null) {
            query = productDetailRepo.findByProductId(productId, pageable);
        } else {
            query = productDetailRepo.findAll(pageable);
        }

        // Ánh xạ ProductDetail thành ProductDetailDTO
        List<ProductDetailReponse> productDetailDTOs = query.getContent().stream()
                .map(ProductDetailMapper::toDTO) // Sử dụng Mapper để chỉ lấy productId
                .collect(Collectors.toList());

        return new ResultResponse<>(productDetailDTOs, query.getTotalElements());
    }

    @Override
    public ResultResponse<?> getProductDetailById(Long id) {
        ProductDetail spct = productDetailRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy spct", 0));
        return new ResultResponse<>(spct, 0L);
    }

    @Override
    public ResultResponse<?> getAllProductDetail(int page, int size, String sortBy) {
        // tạo sort rỗng
        Sort sort = null;

        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        Page<ProductDetail> query = productDetailRepo.findAll(pageable);

        // Ánh xạ ProductDetail thành ProductDetailDTO
        List<ProductDetailReponse> productDetailDTOs = query.getContent().stream()
                .map(ProductDetailMapper::toDTO2) // Sử dụng Mapper để chỉ lấy productId
                .collect(Collectors.toList());

        return new ResultResponse<>(productDetailDTOs, query.getTotalElements());
    }

    @Override
    public ResultResponse<?> searchProductDetailsByName(String productName, int page, int size) {
        Sort sort = null;

        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        Page<ProductDetail> query = productDetailRepo.findByProductName(productName, pageable);

        // Ánh xạ dữ liệu từ ProductDetail thành DTO
        List<ProductDetailReponse> productDetailDTOs = query.getContent().stream()
                .map(ProductDetailMapper::toDTO2) // Sử dụng mapper để convert sang DTO
                .collect(Collectors.toList());

        return new ResultResponse<>(productDetailDTOs, query.getTotalElements());
    }



    @Override
    public ProductDetail findById(Long productDetailId) {
        return productDetailRepo.findById(productDetailId)
                .orElseThrow(() -> new EntityNotFoundException("Khong thay sp id: " + productDetailId));
    }
}
