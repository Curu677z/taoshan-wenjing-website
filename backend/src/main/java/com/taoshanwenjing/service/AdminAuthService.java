package com.taoshanwenjing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taoshanwenjing.common.BusinessException;
import com.taoshanwenjing.config.AdminAuthInterceptor;
import com.taoshanwenjing.dto.LoginRequest;
import com.taoshanwenjing.entity.AdminUser;
import com.taoshanwenjing.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService implements ApplicationRunner {

    private final AdminUserMapper adminUserMapper;
    private final AdminAuthInterceptor adminAuthInterceptor;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${app.auth.init-admin-username:admin}")
    private String initUsername;

    @Value("${app.auth.init-admin-password:taoshan2026}")
    private String initPassword;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Long count = adminUserMapper.selectCount(null);
            if (count == 0) {
                AdminUser user = new AdminUser();
                user.setUsername(initUsername);
                user.setPasswordHash(passwordEncoder.encode(initPassword));
                user.setDisplayName("陶山文景管理员");
                user.setStatus(1);
                adminUserMapper.insert(user);
                log.info("已自动初始化默认后台管理员账号: {}", initUsername);
            }
        } catch (Exception ex) {
            log.warn("初始化默认管理员跳过（请先执行 sql/schema.sql 建表）: {}", ex.getMessage());
        }
    }

    public Map<String, Object> login(LoginRequest req) {
        AdminUser user = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, req.getUsername().trim())
        );
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(401, "账号不存在或已禁用");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        user.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(user);

        String token = adminAuthInterceptor.createToken(user.getUsername());
        return Map.of(
                "token", token,
                "username", user.getUsername(),
                "displayName", user.getDisplayName()
        );
    }
}
