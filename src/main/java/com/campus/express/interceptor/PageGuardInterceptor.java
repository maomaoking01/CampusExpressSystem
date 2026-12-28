package com.campus.express.interceptor;

import com.campus.express.common.Role;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 页面级访问守卫：管理端/学员端页面未登录或角色不符时重定向到登录页
 * （JSON 接口的登录/角色校验仍由 AuthInterceptor 完成）
 */
public class PageGuardInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 不主动创建 Session；无 Session 视为未登录
        HttpSession session = request.getSession(false);
        LoginVO user = session == null ? null : LoginVO.current(session);
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }
        String uri = request.getRequestURI();
        if (uri.startsWith("/admin") && !Role.ADMIN.equals(user.getRole())) {
            response.sendRedirect("/login");
            return false;
        }
        if (uri.startsWith("/student") && !Role.STUDENT.equals(user.getRole())) {
            response.sendRedirect("/login");
            return false;
        }
        return true;
    }
}
