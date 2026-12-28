package com.campus.express.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 个人信息修改请求：字段均可选，传了才修改；改密码需同时传 oldPassword + newPassword
 */
@Data
public class UpdateMeDTO {

    @Size(max = 32, message = "姓名过长")
    private String realName;

    @Pattern(regexp = "1\\d{10}", message = "手机号格式不正确")
    private String phone;

    @Size(min = 6, max = 20, message = "密码长度须为 6-20 位")
    private String newPassword;

    private String oldPassword;
}
