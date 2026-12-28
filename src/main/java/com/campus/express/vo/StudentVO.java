package com.campus.express.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学员列表展示对象（不暴露密码字段）
 */
@Data
public class StudentVO {

    private Long id;

    /** 学号 */
    private String username;

    /** 姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 注册时间 */
    private LocalDateTime createTime;

    /** 当前待取件数 */
    private long waitingCount;

    /** 累计寄件单数 */
    private long expressCount;
}
