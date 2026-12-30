package com.taoshanwenjing.controller;

import com.taoshanwenjing.common.ApiResponse;
import com.taoshanwenjing.config.AdminAuthInterceptor;
import com.taoshanwenjing.dto.LoginRequest;
import com.taoshanwenjing.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(adminAuthService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpServletRequest request) {
        Object username = request.getAttribute(AdminAuthInterceptor.ATTR_ADMIN_USERNAME);
        return ApiResponse.ok(Map.of("username", username == null ? "" : username.toString()));
    }
}
