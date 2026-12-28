package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.dto.LoginDTO;
import com.campus.express.dto.RegisterDTO;
import com.campus.express.dto.UpdateMeDTO;
import com.campus.express.service.AuthService;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证与个人信息接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 学员注册 */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.ok();
    }

    /** 登录：学员学号或管理员账号 */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpSession session) {
        return Result.ok(authService.login(dto, session));
    }

    /** 登出 */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public Result<LoginVO> me(HttpSession session) {
        return Result.ok(authService.me(session));
    }

    /** 修改个人信息（姓名 / 手机号 / 密码） */
    @PutMapping("/me")
    public Result<LoginVO> updateMe(@Valid @RequestBody UpdateMeDTO dto, HttpSession session) {
        return Result.ok(authService.updateMe(dto, session));
    }
}
