package com.example.mansclothes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Không để trống tài khoản")
    private String username;
    @NotBlank(message = "Không để trống tài khoản")
    private String phone;
    @NotBlank(message = "Không để trống mât khẩu")
    private String password;
    @NotBlank(message = "Vui lòng xác nhận lại mật khẩu")
    private String confirmPassword;
    @NotBlank(message = "không để trống email")
    // Biểu thức chính qui
    @Pattern(regexp = "^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$" , message = "Email không hợp lệ")
    private String email;
    @NotBlank(message = "Không để trống tên")
    private String fullName;
}
