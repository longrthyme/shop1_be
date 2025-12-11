package com.example.mansclothes.utils;

import com.example.mansclothes.base.entity.Role;
import com.example.mansclothes.base.entity.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    private SecurityUtils() {}

    public static User getUser() {
        /**
         * cần đoạn check này vì trong AdminConfig khi ứng dụng chạy thì có THÊM MỚI Role và User(tài khoản mặc đinh Admin)
         * vì kế thừa BaseEntiy nên khi thêm mới sẽ thực hiện hàm:
         * public void prePersist() {
         *         this.createAt = LocalDateTime.now();
         *         this.createdBy = securityUtils.getUserName(); // thực hiện lấy User dùng trong SecurityContextHolder
         *         this.updateAt = LocalDateTime.now();
         *         this.updatedBy = SecurityUtils.getUserName(); // thực hiện lấy User dùng trong SecurityContextHolder
         *         this.isDeleted = false;
         *     }
         * Vấn đề: vì đây là lúc ứng dụng khởi tạo(không có ai không đăng nhập) nên trong SecurityContextHolder không có gì
         * nên việc thực hiện lấy ra User trong SecurityContextHolder BÊN DƯỚI sẽ bị lỗi
         *
         * */
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return User.builder().username("ItAdmin").build();
        }
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return (User) securityContext.getAuthentication().getPrincipal();
    }

    public static Long getUserId() {
        return getUser().getId();
    }

    public static String getUserName() {
        return getUser().getUsername();
    }

    public static Role getRole() {
        return getUser().getRole();
    }
}
