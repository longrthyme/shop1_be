package com.example.mansclothes.endpoint;

import com.example.mansclothes.base.entity.Token;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.repo.TokenRepo;
import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.base.service.JwtService;
import com.example.mansclothes.base.service.OtpService;
import com.example.mansclothes.base.service.UserService;
import com.example.mansclothes.constant.TokenType;
import com.example.mansclothes.dto.request.AuthRequest;
import com.example.mansclothes.dto.request.RegisterRequest;
import com.example.mansclothes.dto.response.AuthResponse;
import com.example.mansclothes.socket.MyWebSocketHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Lazy
public class AuthenticateController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRepo tokenRepo;
    private final UserService userService;
    private final MyWebSocketHandler myWebSocketHandler;

    private final OtpService otpService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateAndGetToken(@Valid @RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));

            User user = (User) authentication.getPrincipal();
            String role = user.getRole().getName();
            String username = authRequest.getUsername();
            String jwtToken = jwtService.generateToken(username);

            // Hủy tất cả các token hiện có của người dùng
            revokeAllUserTokens(user);
            saveToken(user, jwtToken, TokenType.ACCESS.toString());
            return ResponseEntity.ok(new AuthResponse(jwtToken, role));

        } catch (InternalAuthenticationServiceException | BadCredentialsException ex) {
            ex.printStackTrace();
            throw new InternalAuthenticationServiceException("Thông tin đăng nhập không chính xác, Vui lòng thử lại!!");
        }
    }

    /**
     * Hủy tất cả các token hiện có của người dùng.
     *
     * @param user Đối tượng User
     */
    private void revokeAllUserTokens(User user) {
        // Tìm tất cả các token hợp lệ của người dùng
        List<Token> validUserTokens = tokenRepo.findAllByUserId(user.getId());
        if (validUserTokens.isEmpty())
            return;
        // Đánh dấu các token đó là hết hạn và bị hủy
        validUserTokens.forEach(token -> tokenRepo.deleteById(token.getId()));
    }

    private void saveToken(User user, String jwtToken, String type) {
        Token token = Token.builder()
                .user(user)
                .token(jwtToken)
                .isExpireTime(false)
                .tokenType(type)
                .build();
        tokenRepo.save(token);
    }

    @PostMapping("/register")
    public ResponseEntity<?> resgister(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @GetMapping("/logout")
    public ResponseEntity<?> logout(@RequestAttribute String username) throws Exception {
        myWebSocketHandler.sendMessageLogout(username);
        return ResponseEntity.ok().build();
    }

    // Step 1: Request OTP
    @PostMapping("/forgot-password")
    public ResponseEntity<?> requestOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email is required"));
        }

        otpService.generateAndSendOtp(email);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));
    }

    // Step 2: Verify OTP (before allowing password reset)
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");

        if (email == null || otp == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and OTP are required"));
        }

        boolean valid = otpService.verifyOtp(email, otp);

        if (valid) {
            return ResponseEntity.ok(Map.of("message", "OTP verified successfully", "valid", true));
        } else {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP", "valid", false));
        }
    }

    // Step 3: Reset Password (after OTP verification)
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        if (email == null || otp == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email, OTP, and new password are required"));
        }

        // Verify OTP one more time before resetting password
        boolean valid = otpService.verifyOtp(email, otp);

        if (!valid) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP"));
        }

        // Reset the password
        userService.resetPassword(email, newPassword);

        return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
    }

}
