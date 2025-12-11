package com.example.mansclothes.base.service;

import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.RegisterRequest;
import com.example.mansclothes.dto.request.UserRequest;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;

public interface UserService {
    Map<String, String> register(RegisterRequest request);

    ResultResponse<?> getAllUser(int page, int limit, String sortBy, Long id);

    ResultResponse<?> getUserById(Long id);

    ResultResponse<?> getUserByPhone(String phone);

    Map<String, String> addUser(UserRequest request);

    List<User> getAllUser();

    @Transactional
    void updateUser(Long id, UserRequest request);

    @Transactional
    void deleteUserandEmp(Long id);

    ResultResponse<?> getUser();

    @Transactional
    void updateUserforUser(UserRequest request);

    @Transactional
    void resetPassword(String email, String newPassword);
}
