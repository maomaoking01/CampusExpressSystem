package com.campus.express.interceptor;

import cn.hutool.json.JSONUtil;
import com.campus.express.common.Result;
import com.campus.express.common.Role;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证与角色拦截器：
 * 1. /api/** 需要登录（Session 中有登录用户）
 * 2. /api/admin/** 仅管理员可访问；/api/student/** 仅学员可访问
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession();
        LoginVO user = LoginVO.current(session);
        if (user == null) {
            return reject(response, 401, "未登录或登录已过期，请重新登录");
        }
        String path = request.getRequestURI();
        if (path.startsWith("/api/admin/") && !Role.ADMIN.equals(user.getRole())) {
            return reject(response, 403, "无权限访问，请使用管理员账号登录");
        }
        if (path.startsWith("/api/student/") && !Role.STUDENT.equals(user.getRole())) {
            return reject(response, 403, "无权限访问，请使用学员账号登录");
        }
        return true;
    }

    /** 拦截并返回统一 JSON 响应（HTTP 状态保持 200，用业务 code 区分） */
    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSONUtil.toJsonStr(Result.fail(code, message)));
        return false;
    }
}
