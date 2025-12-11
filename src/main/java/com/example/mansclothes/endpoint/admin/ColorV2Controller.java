package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Color;
import com.example.mansclothes.base.repo.ColorRepo;
import com.example.mansclothes.base.service.ColorService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ColorRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/color")
@RequiredArgsConstructor
@CrossOrigin
public class ColorV2Controller {
    private final ColorService colorService;
    private final ColorRepo colorRepo;

    @GetMapping("/findAll")

    public ResponseEntity<?> getAllColor(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(colorService.getAllColor(page, limit, sortBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findColorById(@PathVariable Long id) {
        return ResponseEntity.ok(colorService.findColorById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> getAllColor(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            Pageable pageable) {
        Page<Color> colors = colorRepo.search("%"+search+"%", pageable);
        return ResponseEntity.ok(new ResultResponse<>(colors.getContent(), colors.getTotalElements()));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addColor(@RequestBody ColorRequest request) {
        colorService.addColor(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateColor(@RequestBody ColorRequest request, @PathVariable Long id) {
        colorService.updateColor(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteColor(@PathVariable Long id) {
        colorService.deleteColor(id);
        return ResponseEntity.ok().build();
    }
}
