package com.example.mansclothes.base.config;

import com.example.mansclothes.base.entity.Role;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.repo.RoleRepo;
import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.constant.UserConst;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
@Slf4j
@RequiredArgsConstructor
@EnableWebMvc
public class AdminConfig {
    private final RoleRepo roleRepo;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Transactional
    public CommandLineRunner commandLineRunner() {

        return args -> {
            try {
//                setFakeAuthentication();
                // Kiểm tra danh sách ROLE_LIST
                if (UserConst.ROLE_LIST == null || UserConst.ROLE_LIST.isEmpty()) {
                    throw new IllegalArgumentException("ROLE_LIST không được null hoặc rỗng");
                }

                // Truy vấn tất cả các role
                List<Role> roleList = this.roleRepo.findAll((root, query, builder) -> builder.in(root.get("name")).value(UserConst.ROLE_LIST));

                // Thêm các role mặc định
                if (roleList.isEmpty()) {
                    for (String role : UserConst.ROLE_LIST) {
                        Role roleEntity = new Role();
                        roleEntity.setName(role);
                        this.roleRepo.save(roleEntity);
                    }
                }

                // Tạo quản lí mặc định
                Optional<User> userDefault = this.userRepo.findByUsername("admin");
                if (userDefault.isEmpty()) {
                    User user = new User();
                    user.setUsername("admin");
                    user.setPassword(passwordEncoder.encode("123456"));
                    Role roleEntity = this.roleRepo.findByName(UserConst.ROLE_ADMIN).orElseThrow(() -> new IllegalArgumentException("Không thể khởi tạo admin vì chưa set role trong mặc định"));
                    user.setRole(roleEntity);
                    user.setStatus(UserConst.STATUS_ACTIVE);
                    this.userRepo.save(user);
                }
            } finally {
                SecurityContextHolder.clearContext();
            }
        };
    }

    private void setFakeAuthentication() {
        // Tạo một Authentication giả
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                new org.springframework.security.core.userdetails.User("admin", "", new ArrayList<>()),
                null,
                new ArrayList<>()
        );

        // Đặt Authentication vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
