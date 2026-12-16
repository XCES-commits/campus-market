package com.zut.campusmarket.interceptor;

import com.zut.campusmarket.common.BusinessException;
import com.zut.campusmarket.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：校验请求头里的 Authorization: Bearer <token>
 * 通过后把 userId / username 放进 request，Controller 里直接取用。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_USERNAME = "username";

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 浏览器的跨域预检请求直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录：缺少 Authorization 请求头");
        }

        String token = header.substring("Bearer ".length());
        try {
            Claims claims = jwtUtil.parseToken(token);
            request.setAttribute(ATTR_USER_ID, Long.parseLong(claims.getSubject()));
            request.setAttribute(ATTR_USERNAME, claims.get("username", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(401, "token 无效或已过期");
        }

        return true;
    }
}
