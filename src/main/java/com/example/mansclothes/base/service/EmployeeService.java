package com.example.mansclothes.base.service;

import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.UserRequest;
import jakarta.transaction.Transactional;

import java.util.Map;

public interface EmployeeService {
    ResultResponse<?> getAllUser(int page, int limit, String sortBy, Long id);

    ResultResponse<?> getUserById(Long id);

    @Transactional
    void deleteUserandEmp(Long id);

    //ADD NHAN VIEN
    Map<String, String> addEmployee(UserRequest request);

    void updateEmployee(Long id, UserRequest request);
}
