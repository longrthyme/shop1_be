package com.example.mansclothes.endpoint.admin;

import com.example.mansclothes.base.service.EmployeeService;
import com.example.mansclothes.dto.request.UserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/employee")
@RequiredArgsConstructor
@CrossOrigin
public class EmployeeV2Controller {
    private final EmployeeService employeeService;

    @GetMapping("/findAll")
    public ResponseEntity<?> getAllEmployee(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(value = "sortby", required = false) String sortBy,
            @RequestParam(value = "id", required = false ,defaultValue = "4") Long id){
        return ResponseEntity.ok(employeeService.getAllUser(page, limit, sortBy,id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getUserById(id));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody UserRequest request) {
        employeeService.addEmployee(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@RequestBody UserRequest request, @PathVariable Long id) {
        employeeService.updateEmployee(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteUserandEmp(id);
        return ResponseEntity.ok().build();
    }
}
