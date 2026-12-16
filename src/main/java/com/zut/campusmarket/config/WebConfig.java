package com.zut.campusmarket.config;

import com.zut.campusmarket.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")             // 默认 /api 下全部需要登录
                .excludePathPatterns(                   // 白名单：登录、注册、健康检查
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/ping"
                );
    }
}
