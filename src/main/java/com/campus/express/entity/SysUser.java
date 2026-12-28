package com.campus.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表实体：学员 / 管理员共用
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名：学员=学号，管理员=预置 admin */
    private String username;

    /** 密码（BCrypt 密文） */
    private String password;

    /** 姓名 */
    private String realName;

    /** 手机号（学员包裹匹配依据） */
    private String phone;

    /** 角色：STUDENT / ADMIN */
    private String role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
