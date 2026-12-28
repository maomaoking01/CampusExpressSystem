package com.campus.express.controller;

import com.campus.express.common.Role;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面路由：JSP 页面统一放在 /WEB-INF/views/ 下，
 * 页面级登录/角色校验由 PageGuardInterceptor 完成
 */
@Controller
public class PageController {

    /** 登录页 */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** 根路径：按登录角色跳转对应端首页 */
    @GetMapping("/")
    public String root(HttpSession session) {
        LoginVO user = LoginVO.current(session);
        if (user == null) {
            return "redirect:/login";
        }
        return "redirect:" + (Role.ADMIN.equals(user.getRole()) ? "/admin" : "/student");
    }

    // ==================== 管理端页面 ====================

    @GetMapping("/admin")
    public String adminIndex() {
        return "admin/index";
    }

    @GetMapping("/admin/inbound")
    public String adminInbound() {
        return "admin/inbound";
    }

    @GetMapping("/admin/pickup")
    public String adminPickup() {
        return "admin/pickup";
    }

    @GetMapping("/admin/packages")
    public String adminPackages() {
        return "admin/packages";
    }

    @GetMapping("/admin/express")
    public String adminExpress() {
        return "admin/express";
    }

    @GetMapping("/admin/students")
    public String adminStudents() {
        return "admin/students";
    }

    // ==================== 学员端页面 ====================

    @GetMapping("/student")
    public String studentIndex() {
        return "student/index";
    }

    @GetMapping("/student/taken")
    public String studentTaken() {
        return "student/taken";
    }

    @GetMapping("/student/express-new")
    public String studentExpressNew() {
        return "student/express-new";
    }

    @GetMapping("/student/express")
    public String studentExpress() {
        return "student/express";
    }

    @GetMapping("/student/profile")
    public String studentProfile() {
        return "student/profile";
    }
}
