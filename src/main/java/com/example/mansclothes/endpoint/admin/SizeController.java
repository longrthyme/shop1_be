package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Size;
import com.example.mansclothes.base.repo.SizeRepo;
import com.example.mansclothes.base.service.SizeService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;
import com.example.mansclothes.dto.request.SizeRequest;
import com.example.mansclothes.dto.response.SizeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v2/size")
@CrossOrigin
public class SizeController {
    private final SizeService sizeService;
    private final SizeRepo sizeRepo;

    // Inject service
    public SizeController(SizeService sizeService, SizeRepo sizeRepo) {
        this.sizeService = sizeService;
        this.sizeRepo = sizeRepo;
    }

    @PostMapping("/add")
    public ResponseEntity<SizeResponse> addSize(@RequestBody SizeRequest sizeRequest) {
        SizeResponse response = sizeService.add(sizeRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getall")
    public ResponseEntity<?> getAllBrand(
            @RequestParam(value = "page",required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy){
        return  ResponseEntity.ok(sizeService.getAllSize(page, limit, sortBy));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            Pageable pageable){
        Page<Size> sizes = sizeRepo.search("%"+search+"%", pageable);
        return ResponseEntity.ok(new ResultResponse<>(sizes.getContent(), sizes.getTotalElements()));
    }

    @DeleteMapping("/deleteSize/{id}")
    public ResponseEntity<?> deleteSize(@PathVariable Long id){
        sizeService.deleteSize(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateSize(@PathVariable Long id, @RequestBody SizeRequest sizeRequest){
        sizeService.updateSize(id, sizeRequest);
        return ResponseEntity.ok().build();
    }
}
