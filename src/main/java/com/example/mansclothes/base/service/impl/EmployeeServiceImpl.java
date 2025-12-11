package com.example.mansclothes.base.service.impl;
import com.example.mansclothes.base.entity.Role;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.repo.RoleRepo;
import com.example.mansclothes.base.repo.UserRepo;
import com.example.mansclothes.base.service.EmployeeService;
import com.example.mansclothes.constant.UserConst;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.UserRequest;
import com.example.mansclothes.sort.UserSortType;
import com.example.mansclothes.utils.PageAbleUtils;
import com.example.mansclothes.utils.SortUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

import static com.example.mansclothes.sort.CategorySortType.*;
import static com.example.mansclothes.sort.CategorySortType.CREATED_AT_DESC;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private JavaMailSender mailSender;

    private void addRole(User user, String roleName) {
        Role role = roleRepo.findByName(roleName).orElseThrow(()-> new EmptyResultDataAccessException("Role không tồn tại",0));
        user.setRole(role);
    }

    @Override
    public ResultResponse<?> getAllUser(int page, int limit, String sortBy, Long id) {
        //tạo sort rỗng
        Sort sort = null;

        //Lấy kiểu sắp xếp từ UserSortType
        UserSortType type = UserSortType.fromStringUser(sortBy);
        //test1
        //Xử lý sắp xếp dựa trên kiểu sắp xếp lấy được
        switch (type) {
            case NAME_ASC -> sort = SortUtil.getSortOption(NAME_ASC.getFieldName(), NAME_ASC.getSortType());
            case NAME_DESC -> sort = SortUtil.getSortOption(NAME_DESC.getFieldName(), NAME_DESC.getSortType());
            case CREATED_AT_ASC -> sort = SortUtil.getSortOption(CREATED_AT_ASC.getFieldName(), CREATED_AT_ASC.getSortType());
            case CREATED_AT_DESC -> sort = SortUtil.getSortOption(CREATED_AT_DESC.getFieldName(), CREATED_AT_DESC.getSortType());
            case null -> {
            }
        }

        //Tạo Pageable với thông tin phân trang và sắp xếp
        Pageable pageable = PageAbleUtils.getPageable(page, limit, sort);

        //Truy vấn dữ liệu từ userRepo
        Page<User> query = userRepo.findAllByRoleId(id,pageable);

        //Trả về kết quả
        return new ResultResponse<>(query.getContent(), query.getTotalElements());
    }

    @Override
    public ResultResponse<?> getUserById(Long id) {
        User user = userRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Không tìm thấy user", 0));
        return new ResultResponse<>(user, 0L);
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
    public void deleteUserandEmp(Long id) {
        //kiểm tra màu có tồn tại không
        User exist = userRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("User không tồn tại", 0));
        exist.setIsDeleted(true);
        userRepo.save(exist);
    }

    //ADD NHAN VIEN
    @Override
    public Map<String, String> addEmployee(UserRequest request) {
        User newUser = new User();
        Map<String, String> map = new HashMap<>();

        // Kiểm tra trùng lặp
        if (userRepo.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }
        if (userRepo.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã tồn tại.");
        }

        // Gán quyền ROLE_EMP cho nhân viên mới
        addRole(newUser, UserConst.ROLE_EMP);

        // Thiết lập thông tin tài khoản
        newUser.setUsername(request.getUsername());
        String defaultPassword = "123"; // Mật khẩu mặc định
        newUser.setPassword(passwordEncoder.encode(defaultPassword)); // Mã hóa mật khẩu
        newUser.setEmail(request.getEmail());
        newUser.setFullName(request.getFullName());
        newUser.setAddress(request.getAddress());
        newUser.setPhone(request.getPhone());
        newUser.setAvatarUrl(request.getAvatarUrl());
        newUser.setIsDeleted(request.getIsDeleted());

        userRepo.save(newUser);

        // Gửi email chào mừng
        sendWelcomeEmail(request.getEmail(), request.getUsername(), defaultPassword);

        // Thêm phản hồi thành công
        map.put("message", "OK");
        return map;
    }

    private void sendWelcomeEmail(String toEmail, String username, String password) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Chào mừng bạn đến với QuickByShop!");
            message.setText("Chào mừng bạn đến với QuickByShop! \n\n" +
                    "Thông tin tài khoản của bạn:\n" +
                    "Username: " + username + "\n" +
                    "Password: " + password + "\n\n" +
                    "Vui lòng đăng nhập và thay đổi mật khẩu.");
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
            // Log error hoặc xử lý theo cách khác nếu cần thiết
        }
    }

    @Override
    public void updateEmployee(Long id, UserRequest request) {
        // Kiểm tra tính hợp lệ của tên
        isValidName(request.getFullName());

        // Tìm nhân viên trong cơ sở dữ liệu
        User exist = userRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("User không tồn tại", 0));

        boolean isUsernameUpdated = !exist.getUsername().equals(request.getUsername());
        boolean isPasswordUpdated = request.getPassword() != null && !request.getPassword().isEmpty();

        // Kiểm tra trùng lặp username nếu khác username hiện tại
        if (isUsernameUpdated && userRepo.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã được sử dụng.");
        }

        // Kiểm tra trùng lặp email nếu khác email hiện tại
        if (!exist.getEmail().equals(request.getEmail()) && userRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        // Kiểm tra trùng lặp số điện thoại nếu khác số hiện tại
        if (request.getPhone() != null &&
                (exist.getPhone() == null || !request.getPhone().equals(request.getPhone())) &&
                userRepo.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại đã được sử dụng.");
        }

        // Cập nhật thông tin mới
        exist.setEmail(request.getEmail());
        exist.setFullName(request.getFullName());
        exist.setAddress(request.getAddress());
        exist.setPhone(request.getPhone());
        exist.setAvatarUrl(request.getAvatarUrl());
        exist.setIsDeleted(request.getIsDeleted());

        // Cập nhật username nếu thay đổi
        if (isUsernameUpdated) {
            exist.setUsername(request.getUsername());
        }

        // Mã hóa mật khẩu mới nếu có thay đổi
        if (isPasswordUpdated) {
            exist.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Lưu thay đổi vào cơ sở dữ liệu
        userRepo.save(exist);

        // Gửi email chỉ khi có thay đổi username hoặc password
        if (isUsernameUpdated || isPasswordUpdated) {
            sendUpdateEmail(request.getEmail(), request.getUsername(), isPasswordUpdated ? request.getPassword() : null);
        }
    }

    // Phương thức gửi email thông báo cập nhật
    private void sendUpdateEmail(String toEmail, String username, String password) {
        try {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Thông tin tài khoản của bạn đã được cập nhật");

        // Nội dung email
        message.setText("Chào bạn,\n\n" +
                "Thông tin tài khoản của bạn đã được cập nhật:\n" +
                "Username: " + username + "\n" +
                "Password: " + password + "\n" +
                "Nếu bạn không yêu cầu cập nhật này, vui lòng liên hệ với chúng tôi.");

        mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send update email: " + e.getMessage());
            // Log error hoặc xử lý theo cách khác nếu cần thiết
        }
    }
}
