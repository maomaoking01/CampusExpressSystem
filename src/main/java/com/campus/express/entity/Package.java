package com.campus.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 包裹表实体：入库 + 取件信息（取件信息直接写回本表）
 */
@Data
@TableName("package")
public class Package {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 快递单号 */
    private String expressNo;

    /** 快递公司 */
    private String company;

    /** 收件人姓名 */
    private String receiverName;

    /** 收件人手机号（取件核验手机后 4 位） */
    private String receiverPhone;

    /** 收件人学号（选填，仅检索用） */
    private String receiverStudentNo;

    /** 货架号/格口编号 */
    private String shelfNo;

    /** 取件码（6 位数字，系统生成，唯一） */
    private String pickupCode;

    /** 状态：0 待取 / 1 已取 */
    private Integer status;

    /** 入库经办人 */
    private String inOperator;

    /** 入库时间 */
    private LocalDateTime inboundTime;

    /** 取件时间 */
    private LocalDateTime takenTime;

    /** 取件经办人 */
    private String takeOperator;

    /** 是否代取：0 否 / 1 是 */
    private Integer isAgent;

    /** 代取人姓名 */
    private String agentName;

    /** 代取人手机号 */
    private String agentPhone;

    /** 代取人与收件人关系（选填） */
    private String agentRelation;

    /** 催取标记：0 否 / 1 是 */
    private Integer remindFlag;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 非数据库字段：是否超期（查询时按入库时间动态计算） */
    @TableField(exist = false)
    private Boolean overdue;
}
