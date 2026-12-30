package com.taoshanwenjing.config;

import com.taoshanwenjing.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

/**
 * 极简无状态 HMAC-SHA256 Token 生成与校验拦截器（不引入重型 Spring Security 过滤链，也不依赖 Redis）。
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_ADMIN_USERNAME = "adminUsername";

    @Value("${app.auth.token-secret}")
    private String tokenSecret;

    @Value("${app.auth.token-expire-hours:168}")
    private long tokenExpireHours;

    public String createToken(String username) {
        long expireAt = Instant.now().plusSeconds(tokenExpireHours * 3600).getEpochSecond();
        String payload = username + ":" + expireAt;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    public String verifyAndExtractUsername(String token) {
        if (!StringUtils.hasText(token) || !token.contains(".")) {
            throw new BusinessException(401, "未登录或登录状态无效");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            throw new BusinessException(401, "登录凭证格式错误");
        }
        String expectedSig = sign(parts[0]);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(401, "登录凭证校验失败");
        }

        String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        int sep = decoded.lastIndexOf(':');
        if (sep <= 0) {
            throw new BusinessException(401, "登录凭证无效");
        }
        String username = decoded.substring(0, sep);
        long expireAt = Long.parseLong(decoded.substring(sep + 1));
        if (Instant.now().getEpochSecond() > expireAt) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        return username;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authHeader = request.getHeader("Authorization");
        String token = (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer "))
                ? authHeader.substring(7).trim()
                : "";
        String username = verifyAndExtractUsername(token);
        request.setAttribute(ATTR_ADMIN_USERNAME, username);
        return true;
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC sign error", ex);
        }
    }
}
