package com.campus.express.vo;

import com.campus.express.entity.SysUser;
import jakarta.servlet.http.HttpSession;
import lombok.Data;

/**
 * 登录用户信息：存入 Session，供拦截器与业务代码读取
 */
@Data
public class LoginVO {

    /** Session 中存储登录用户的属性名 */
    public static final String SESSION_KEY = "loginUser";

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String role;

    public static LoginVO from(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.id = user.getId();
        vo.username = user.getUsername();
        vo.realName = user.getRealName();
        vo.phone = user.getPhone();
        vo.role = user.getRole();
        return vo;
    }

    /** 从 Session 取当前登录用户（受保护接口下必非空） */
    public static LoginVO current(HttpSession session) {
        return (LoginVO) session.getAttribute(SESSION_KEY);
    }
}
