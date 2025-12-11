package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.service.UserService;
import com.example.mansclothes.dto.request.UserRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/user")
@CrossOrigin
@RequiredArgsConstructor
public class UserV1Controller {
    private final UserService userService;

    @GetMapping("/id")
    public ResponseEntity<?> getUserById() {
        return ResponseEntity.ok(userService.getUser());
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateColor(@RequestBody UserRequest request) {
        userService.updateUserforUser(request);
        return ResponseEntity.ok().build();
    }
}
