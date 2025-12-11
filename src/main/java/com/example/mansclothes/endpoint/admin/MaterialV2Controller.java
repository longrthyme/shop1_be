package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.Material;
import com.example.mansclothes.base.repo.MaterialRepo;
import com.example.mansclothes.base.service.MaterialService;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.MaterialRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/v2/material")
public class MaterialV2Controller {
    @Autowired
    MaterialService materialService;
    @Autowired
    private MaterialRepo materialRepo;

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllColor(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(materialService.getallResultResponse(page, limit, sortBy));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            Pageable pageable){
        Page<Material> materials = materialRepo.search("%"+search+"%", pageable);
        return ResponseEntity.ok(new ResultResponse<>(materials.getContent(), materials.getTotalElements()));
    }

    public MaterialV2Controller(MaterialService materialService) {
        this.materialService = materialService;
    }
    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody  MaterialRequest material) {
        materialService.addMaterial(material);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@RequestBody MaterialRequest material, @PathVariable Long id) {
        materialService.updateMaterial(id, material);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.finbyid(id));
    }

}
