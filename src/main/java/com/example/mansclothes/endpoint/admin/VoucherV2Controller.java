package com.example.mansclothes.endpoint.admin;


import com.example.mansclothes.base.service.VoucherService;
import com.example.mansclothes.dto.PageInfo;
import com.example.mansclothes.dto.request.VoucherRequests;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/v2/voucher")
public class VoucherV2Controller {
    private final VoucherService service;

    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody VoucherRequests voucherRequests) {
        service.add(voucherRequests);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/findAll")
    public PageInfo<?> getAllCategory(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,  // Đổi 'limit' thành 'size'
            @RequestParam(value = "sortby", required = false) String sortBy) {
        // Gọi phương thức service để lấy dữ liệu phân trang

        // Trả về ResponseEntity với mã trạng thái OK
        return service.getAResultResponse(page, size, sortBy);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteVoucher(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@RequestBody VoucherRequests voucherRequests, @PathVariable Long id) {
        service.update(id, voucherRequests);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<?> getVoucherById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getVoucherResponse(id));
    }


}
