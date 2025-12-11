package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.base.entity.ProductDetailHistory;
import com.example.mansclothes.base.repo.ProductDetailHistoryRepo;
import com.example.mansclothes.base.repo.ProductDetailRepo;
import com.example.mansclothes.base.repo.ProductRepo;
import com.example.mansclothes.base.service.ProductDetailHistorySerVice;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductDetailHistoryRequest;
import com.example.mansclothes.dto.response.PDHistoryResponse;
import com.example.mansclothes.mapper.PDHistoryMapper;
import com.example.mansclothes.sort.PDHistorySortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductDetailHistorySerImpl implements ProductDetailHistorySerVice {
    private final ProductDetailRepo productDetailRepo;
    private final ProductDetailHistoryRepo productDetailHistoryRepo;
    private final ProductRepo productRepo;

    @Override
    public ResultResponse<?> getAllPDHistory(int page, int limit, String sortBy) {
        // Tạo sort rỗng
        Sort sort = null;

        // Lấy kiểu sắp xếp từ PDHistorySortType
        PDHistorySortType type = PDHistorySortType.fromPDHistorySortType(sortBy);

        // Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(PDHistorySortType.NAME_ASC.getFieldName(), PDHistorySortType.NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(PDHistorySortType.NAME_DESC.getFieldName(), PDHistorySortType.NAME_DESC.getSortType());
            case CREATED_AT_ASC -> sort = SortUtil.getSortOption(PDHistorySortType.CREATED_AT_ASC.getFieldName(), PDHistorySortType.CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC -> sort = SortUtil.getSortOption(PDHistorySortType.CREATED_AT_DESC.getFieldName(), PDHistorySortType.CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        // Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, limit, sort);

        // Truy vấn dữ liệu từ productDetailHistoryRepo
        Page<ProductDetailHistory> query = productDetailHistoryRepo.findAll(pageable);

        // Ánh xạ sang PDHistoryResponse
        Page<PDHistoryResponse> responsePage = query.map(PDHistoryMapper::toDTO);

        // Trả về kết quả
        return new ResultResponse<>(responsePage.getContent(), responsePage.getTotalElements());
    }


    @Override
    public void addProductQuantity(Long productDetailId, ProductDetailHistoryRequest request) {
        // Tìm ProductDetail
        ProductDetail productDetail = productDetailRepo.findById(productDetailId)
                .orElseThrow(() -> new RuntimeException("ProductDetail not found"));

        // Cập nhật số lượng
        productDetail.setQuantity(productDetail.getQuantity() + request.getQuantityAdded());
        // Cập nhật giá sản phẩm
        productDetail.setInputPrice(request.getPurchasePrice());
        productDetail.setPrice(request.getSalePrice());
        productDetailRepo.save(productDetail);

        // Lưu lịch sử
        ProductDetailHistory history = new ProductDetailHistory(
                productDetail,
                request.getQuantityAdded(),
                request.getPurchasePrice(),
                request.getSalePrice(),
                request.getImportDate()
        );
        productDetailHistoryRepo.save(history);
    }

    @Override
    public ResultResponse<?> getAllPDHistoryByPDID(int page, int limit, String sortBy, Long PDid) {
        // Tạo sort rỗng
        Sort sort = null;

        // Lấy kiểu sắp xếp từ PDHistorySortType
        PDHistorySortType type = PDHistorySortType.fromPDHistorySortType(sortBy);

        // Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(PDHistorySortType.NAME_ASC.getFieldName(), PDHistorySortType.NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(PDHistorySortType.NAME_DESC.getFieldName(), PDHistorySortType.NAME_DESC.getSortType());
            case CREATED_AT_ASC -> sort = SortUtil.getSortOption(PDHistorySortType.CREATED_AT_ASC.getFieldName(), PDHistorySortType.CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC -> sort = SortUtil.getSortOption(PDHistorySortType.CREATED_AT_DESC.getFieldName(), PDHistorySortType.CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        // Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, limit, sort);

        // Truy vấn dữ liệu từ productDetailHistoryRepo
        Page<ProductDetailHistory> query = productDetailHistoryRepo.findAllByProductDetailId(pageable,PDid);

        // Ánh xạ sang PDHistoryResponse
        Page<PDHistoryResponse> responsePage = query.map(PDHistoryMapper::toDTO);

        // Trả về kết quả
        return new ResultResponse<>(responsePage.getContent(), responsePage.getTotalElements());
    }

}
