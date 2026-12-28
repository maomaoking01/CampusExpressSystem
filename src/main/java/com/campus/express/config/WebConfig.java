package com.campus.express.config;

import com.campus.express.interceptor.AuthInterceptor;
import com.campus.express.interceptor.PageGuardInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册拦截器
 * 1. AuthInterceptor：/api/** JSON 接口的登录与角色校验
 * 2. PageGuardInterceptor：管理端/学员端页面的登录与角色校验（重定向到登录页）
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
                .addPathPatterns("/api/**")
                // 注册与登录接口放行
                .excludePathPatterns("/api/auth/login", "/api/auth/register");
        registry.addInterceptor(new PageGuardInterceptor())
                .addPathPatterns("/admin/**", "/student/**");
    }
}
