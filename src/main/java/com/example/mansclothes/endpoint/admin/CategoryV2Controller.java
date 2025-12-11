package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Category;
import com.example.mansclothes.base.repo.CategoryRepo;
import com.example.mansclothes.base.service.CategoryService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.CategoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v2/category")
@RequiredArgsConstructor
@CrossOrigin
public class CategoryV2Controller {

    private final CategoryService categoryService;
    private final CategoryRepo categoryRepo;

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllCategory(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(categoryService.getAllCategory(page, limit, sortBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findCategoryByID(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.findCategoryById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            Pageable pageable){
        Page<Category> categories = categoryRepo.search("%"+search+"%", pageable);
        return ResponseEntity.ok(new ResultResponse<>(categories.getContent(), categories.getTotalElements()));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addCategory(@RequestBody CategoryRequest request) {
        categoryService.addCategory(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateCategory(@RequestBody CategoryRequest request, @PathVariable Long id) {
        categoryService.updateCategory(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }
}
