package com.example.mansclothes.base.entity;

import com.example.mansclothes.constant.UserConst;
import com.example.mansclothes.utils.SecurityUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Setter
@Getter
public class User extends BaseEntity implements UserDetails {
    @Column(unique = true)
    private String username;
    private String password;
    private String fullName;
    @Column(unique = true)
    private String email;
    private String phone;
    private String address;
    private Boolean isEnable;
    private Integer status;

    private String avatarUrl;

    @OneToMany(mappedBy = "user",fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REMOVE})
    @JsonManagedReference
    private List<Token> tokens;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

    public void preUpdate() {
        this.setUpdateAt(LocalDateTime.now());
    }

    @Override
    public void prePersist() {
        this.isEnable = Boolean.FALSE;
        this.status = UserConst.STATUS_NON_EMAIL_VERIFIED;
        this.setCreateAt(LocalDateTime.now());
        this.setUpdateAt(LocalDateTime.now());
        this.setIsDeleted(false);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority(role.getName()));
    }

    /**
     * phương thức getUsername() có nhiệm vụ trả về thông tin dùng để xác định danh tính của người dùng khi họ đăng nhập.
     * Thông tin này mặc định là username, nhưng nếu bạn muốn sử dụng email hoặc một trường khác như mã code,
     * bạn chỉ cần chỉnh sửa phương thức getUsername() để trả về email hoặc mã code của người dùng.
        @Override
        public String getUsername() {
          return this.email;
        }
     * */
    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }
    /**
     * Mục đích chính của những phương thức này là giúp Spring Security quản lý trạng thái của tài khoản người dùng, ví dụ như:
     * Kiểm tra xem tài khoản đã bị khóa hay hết hạn chưa.
     * Kiểm tra xem thông tin đăng nhập còn hợp lệ không.
     * Kiểm tra xem tài khoản có được kích hoạt hay không.
     */

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
