package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.TagService;
import com.example.mansclothes.dto.request.TagContentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/v2/tag")
public class TagController {
    @Autowired
    private TagService tagServiceervice;

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllTag(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,

            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,

            @RequestParam(value = "sortby", required = false) String sortBy) {
        return ResponseEntity.ok(tagServiceervice.getAllTags(page, limit, sortBy));

    }


    public TagController(TagService tagServiceervice) {
        this.tagServiceervice = tagServiceervice;
    }

     @PostMapping("/add")
    public ResponseEntity<?> add( @RequestBody TagContentRequest tagContentRequest){
        tagServiceervice.add(tagContentRequest);

          return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@RequestBody TagContentRequest tagContentRequest,@PathVariable Long id){
        tagServiceervice.update(id,tagContentRequest);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/Delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        tagServiceervice.delete(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id){
        return ResponseEntity.ok(tagServiceervice.finbyId(id));
    }

}
