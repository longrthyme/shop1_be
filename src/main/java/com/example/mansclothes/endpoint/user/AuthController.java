package com.example.mansclothes.endpoint.user;

import com.example.mansclothes.base.service.impl.JwtServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final JwtServiceImpl jwtService;

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        try {
            // Giả sử refreshToken vẫn là một JWT mà JwtServiceImpl có thể giải mã để lấy username.
            String username = jwtService.extractUsername(refreshToken);

            // Tạo access token và refresh token mới
            String newAccessToken = jwtService.generateToken(username);
            String newRefreshToken = jwtService.generateRefreshToken(username);

            Map<String, String> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("refreshToken", newRefreshToken);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Nếu giải mã thất bại hoặc refresh không hợp lệ
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Refresh token không hợp lệ hoặc đã hết hạn");
        }
    }
}