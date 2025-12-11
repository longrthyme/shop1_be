package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Category;
import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.base.repo.ColorRepo;
import com.example.mansclothes.base.service.ColorService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ColorRequest;
import com.example.mansclothes.mapper.ColorMapper;
import com.example.mansclothes.sort.ColorSortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import static com.example.mansclothes.sort.CategorySortType.*;

@Service
@RequiredArgsConstructor
//tạo colorServiceImpl(chứa code của các chức năng chính)
public class ColorServiceImpl implements ColorService {
    private final ColorRepo colorRepo;


    // Validate cho tên màu với tiếng Việt (bao gồm cả dấu và khoảng trắng)
    private void isValidName(String name) {
        if (!name.matches("^[aAàÀảẢãÃáÁạẠăĂằẰẳẲẵẴắẮặẶâÂầẦẩẨẫẪấẤậẬbBcCdDđĐeEèÈẻẺẽẼéÉẹẸêÊềỀểỂễỄếẾệỆ\n" +
                "fFgGhHiIìÌỉỈĩĨíÍịỊjJkKlLmMnNoOòÒỏỎõÕóÓọỌôÔồỒổỔỗỖốỐộỘơƠờỜởỞỡỠớỚợỢpPqQrRsStTu\n" +
                "UùÙủỦũŨúÚụỤưƯừỪửỬữỮứỨựỰvVwWxXyYỳỲỷỶỹỸýÝỵỴzZ ]+$")) {
            throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt hoặc số");
        }
    }



    @Transactional
    @Override
    //thêm màu mới
    public void addColor(ColorRequest request){
        isValidName(request.getName());
        if (colorRepo.existsByName(request.getName())) {
            throw new IllegalArgumentException("Tên màu đã tồn tại.");
        }
        if (colorRepo.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Mã màu đã tồn tại.");
        }
        colorRepo.save(ColorMapper.mapRequestToEntity(request));
    }

    @Transactional
    @Override
    public void updateColor(Long id, ColorRequest request) {
        isValidName(request.getName());
        Color exist = colorRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Màu không tồn tại", 0));
        // Kiểm tra trùng tên chỉ khi tên mới khác với tên hiện tại
        if (!exist.getName().equals(request.getName()) && colorRepo.existsByName(request.getName())) {
            throw new IllegalArgumentException("Tên màu đã tồn tại.");
        }
        if (!exist.getCode().equals(request.getCode()) && colorRepo.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Mã màu đã tồn tại.");
        }
        exist.setName(request.getName());
        exist.setCode(request.getCode());
        exist.setStatus(request.getStatus());
        exist.setIsDeleted(request.isDeleted());
        colorRepo.save(exist);
    }

    @Transactional
    @Override
    public void deleteColor(Long id) {
        //kiểm tra màu có tồn tại không
        Color exist = colorRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Màu không tồn tại", 0));
        exist.setIsDeleted(true);
        colorRepo.save(exist);
    }

    @Override
    public ResultResponse<?> getAllColor(int page, int size, String sortBy) {
        //tạo sort rỗng
        Sort sort = null;

        //Lấy kiểu sắp xếp từ ColorSortType
        ColorSortType type = ColorSortType.fromStringColor(sortBy);
        //test1
        //Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(NAME_ASC.getFieldName(), NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(NAME_DESC.getFieldName(), NAME_DESC.getSortType());
            case CREATED_AT_ASC -> sort = SortUtil.getSortOption(CREATED_AT_ASC.getFieldName(), CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC -> sort = SortUtil.getSortOption(CREATED_AT_DESC.getFieldName(), CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        //Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, size, sort);

        //Truy vấn dữ liệu từ colorRepo
        Page<Color> query = colorRepo.findAll(pageable);

        //Trả về kết quả
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public ResultResponse<?> findColorById(Long id) {
        Color color = colorRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy màu", 0));
        return new ResultResponse<>(color, 0L);
    }
}
