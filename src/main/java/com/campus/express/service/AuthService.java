package com.campus.express.service;

import com.campus.express.dto.LoginDTO;
import com.campus.express.dto.RegisterDTO;
import com.campus.express.dto.UpdateMeDTO;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;

/**
 * 认证服务：注册 / 登录 / 个人信息
 */
public interface AuthService {

    /** 学员注册 */
    void register(RegisterDTO dto);

    /** 登录，登录信息写入 Session */
    LoginVO login(LoginDTO dto, HttpSession session);

    /** 当前登录用户信息 */
    LoginVO me(HttpSession session);

    /** 修改个人信息（姓名 / 手机号 / 密码），返回更新后的登录信息 */
    LoginVO updateMe(UpdateMeDTO dto, HttpSession session);
}
