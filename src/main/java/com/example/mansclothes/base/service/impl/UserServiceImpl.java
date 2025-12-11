package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.Role;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.repo.RoleRepo;
import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.base.service.UserService;
import com.example.mansclothes.constant.UserConst;
import com.example.mansclothes.dto.request.RegisterRequest;
import com.example.mansclothes.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.UserRequest;
import com.example.mansclothes.sort.UserSortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import static com.example.mansclothes.sort.UserSortType.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Map<String, String> register(RegisterRequest request) {
        Map<String, String> map = new HashMap<>();
        User newUser = new User();
        if (!Objects.equals(request.getPassword().trim(), request.getConfirmPassword().trim())) {
            throw new IllegalArgumentException("Mật khẩu không trùng khớp");
        }
        if (isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tai!!!");
        }
        if (isValidUserName(request.getUsername())) {
            throw new IllegalArgumentException("Tài khoản đã tồn tại!!!");
        }
        addRole(newUser, UserConst.ROLE_USER);
        newUser.setUsername(request.getUsername());
        newUser.setPhone(request.getPhone());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setEmail(request.getEmail());
        newUser.setFullName(request.getFullName());
        newUser.setAddress("Việt Nam");
        userRepo.save(newUser);
        map.put("result", "Đăng kí thành công");
        return map;
    }

    private void addRole(User user, String roleName) {
        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new EmptyResultDataAccessException("Role không tồn tại", 0));
        user.setRole(role);
    }

    private boolean isValidUserName(String username) {
        return userRepo.existsByUsername(username);
    }

    private boolean isValidEmail(String email) {
        return userRepo.existsByEmail(email);
    }

    @Override
    public ResultResponse<?> getAllUser(int page, int limit, String sortBy, Long id) {
        // tạo sort rỗng
        Sort sort = null;

        // Lấy kiểu sắp xếp từ UserSortType
        UserSortType type = UserSortType.fromStringUser(sortBy);
        // test1
        // Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(NAME_ASC.getFieldName(), NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(NAME_DESC.getFieldName(), NAME_DESC.getSortType());
            case CREATED_AT_ASC ->
                sort = SortUtil.getSortOption(CREATED_AT_ASC.getFieldName(), CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC ->
                sort = SortUtil.getSortOption(CREATED_AT_DESC.getFieldName(), CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        // Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, limit, sort);

        // Truy vấn dữ liệu từ userRepo
        Page<User> query = userRepo.findAllByRoleId(id, pageable);

        // Trả về kết quả
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public ResultResponse<?> getUserById(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy user", 0));
        return new ResultResponse<>(user, 0L);
    }

    @Override
    public ResultResponse<?> getUserByPhone(String phone) {
        User user = userRepo.findByPhone(phone)
                .orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy user", 0));
        return new ResultResponse<>(user, 0L);
    }

    @Override
    public Map<String, String> addUser(UserRequest request) {
        User newUser = new User();
        Map<String, String> map = new HashMap<>();
        if (userRepo.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã tồn tại.");
        }
        addRole(newUser, UserConst.ROLE_USER);
        newUser.setFullName(request.getFullName());
        newUser.setAddress(request.getAddress());
        newUser.setPhone(request.getPhone());
        // newUser.setIsDeleted(false);
        userRepo.save(newUser);
        map.put("message", "OK");
        return map;
    }

    @Override
    public List<User> getAllUser() {
        return userRepo.findAll();
    }

    // Validate cho tên màu với tiếng Việt (bao gồm cả dấu và khoảng trắng)
    private void isValidName(String name) {
        if (!name.matches("^[aAàÀảẢãÃáÁạẠăĂằẰẳẲẵẴắẮặẶâÂầẦẩẨẫẪấẤậẬbBcCdDđĐeEèÈẻẺẽẼéÉẹẸêÊềỀểỂễỄếẾệỆ\n" +
                "fFgGhHiIìÌỉỈĩĨíÍịỊjJkKlLmMnNoOòÒỏỎõÕóÓọỌôÔồỒổỔỗỖốỐộỘơƠờỜởỞỡỠớỚợỢpPqQrRsStTu\n" +
                "UùÙủỦũŨúÚụỤưƯừỪửỬữỮứỨựỰvVwWxXyYỳỲỷỶỹỸýÝỵỴzZ ]+$")) {
            throw new IllegalArgumentException("Tên không được chứa ký tự đặc biệt hoặc số");
        }
    }

    @Transactional
    @Override
    public void updateUser(Long id, UserRequest request) {
        isValidName(request.getFullName());
        User exist = userRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("User không tồn tại", 0));
        // Kiểm tra trùng tên chỉ khi tên mới khác với tên hiện tại
        if (!exist.getEmail().equals(request.getEmail()) && userRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }
        if (request.getPhone() != null &&
                (exist.getPhone() == null || !request.getPhone().equals(exist.getPhone())) &&
                userRepo.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã được sử dụng.");
        }
        exist.setEmail(request.getEmail());
        exist.setFullName(request.getFullName());
        exist.setAddress(request.getAddress());
        exist.setPhone(request.getPhone());
        exist.setAvatarUrl(request.getAvatarUrl());
        exist.setIsDeleted(request.getIsDeleted());
        userRepo.save(exist);
    }

    @Transactional
    @Override
    public void deleteUserandEmp(Long id) {
        // kiểm tra màu có tồn tại không
        User exist = userRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("User không tồn tại", 0));
        exist.setIsDeleted(true);
        userRepo.save(exist);
    }

    @Override
    public ResultResponse<?> getUser() {
        Long id = SecurityUtils.getUserId();
        User user = userRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy user", 0));
        return new ResultResponse<>(user, 0L);
    }

    @Transactional
    @Override
    public void updateUserforUser(UserRequest request) {
        isValidName(request.getFullName());
        Long id = SecurityUtils.getUserId();
        User exist = userRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("User không tồn tại", 0));

        // Kiểm tra email có thay đổi hay không
        if (!exist.getEmail().equals(request.getEmail()) && userRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        // Kiểm tra số điện thoại có thay đổi hay không
        if (request.getPhone() != null &&
                (exist.getPhone() == null || !request.getPhone().equals(exist.getPhone())) &&
                userRepo.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã được sử dụng.");
        }

        // Cập nhật các thông tin khác
        exist.setUsername(request.getUsername());
        exist.setEmail(request.getEmail());
        exist.setFullName(request.getFullName());
        exist.setAddress(request.getAddress());
        exist.setPhone(request.getPhone());
        exist.setAvatarUrl(request.getAvatarUrl());

        // Kiểm tra nếu mật khẩu được thay đổi
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            // Nếu mật khẩu mới không trống và khác mật khẩu cũ, thì mã hóa lại mật khẩu
            if (!passwordEncoder.matches(request.getPassword(), exist.getPassword())) {
                exist.setPassword(passwordEncoder.encode(request.getPassword()));
            }
        }

        // Lưu cập nhật vào DB
        userRepo.save(exist);
    }

    @Transactional
    @Override
    public void resetPassword(String email, String newPassword) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy user với email: " + email, 0));

        // Encode and update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
    }

}