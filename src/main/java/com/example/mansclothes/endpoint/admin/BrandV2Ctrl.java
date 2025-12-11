package com.example.mansclothes.endpoint.admin;


import com.example.mansclothes.base.entity.Brand;
import com.example.mansclothes.base.repo.BrandRepo;
import com.example.mansclothes.base.service.BrandService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.BrandRequets;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/brand")
@RequiredArgsConstructor
@CrossOrigin
public class BrandV2Ctrl {
    private final BrandService brandService;
    private final BrandRepo brandRepo;

    @GetMapping("/getall")
    public ResponseEntity<?> getAllBrand(
            @RequestParam(value = "page",required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy){
        return ResponseEntity.ok(brandService.getAllBrands(page, limit, sortBy));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            Pageable pageable){
        Page<Brand> brands = brandRepo.search("%"+search+"%", pageable);
        return ResponseEntity.ok(new ResultResponse<>(brands.getContent(), brands.getTotalElements()));
    }

    @PostMapping("/addBrand")
    public ResponseEntity<?> addBrand(@RequestBody BrandRequets brandRequets){
        brandService.addBrand(brandRequets);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/deleteBrand/{id}")
    public ResponseEntity<?> deleteBrand(@PathVariable Long id){
        brandService.deleteBrand(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateBrand(@PathVariable Long id, @RequestBody BrandRequets brandRequets){
        try {
            brandService.updateBrand(id, brandRequets);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            // Trả về lỗi 400
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // Trả về lỗi 500
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error: " + e.getMessage());
        }
    }

}
