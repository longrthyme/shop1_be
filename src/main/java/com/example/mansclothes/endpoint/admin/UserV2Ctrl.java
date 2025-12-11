package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.service.UserService;
import com.example.mansclothes.dto.request.UserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v2/user")
@RequiredArgsConstructor
@CrossOrigin
public class UserV2Ctrl {
    private final UserService userService;

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllUser(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy,
            @RequestParam(value = "id", required = false ,defaultValue = "2") Long id){
        return ResponseEntity.ok(userService.getAllUser(page, limit, sortBy,id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/User/{phone}")
    public ResponseEntity<?> getUserByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(userService.getUserByPhone(phone));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUser( @RequestBody UserRequest request) {
        userService.addUser(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateColor(@RequestBody UserRequest request, @PathVariable Long id) {
        userService.updateUser(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUserandEmp(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/getAll")
    public List<User> getAllUser(){
       return userService.getAllUser();
    }
}
