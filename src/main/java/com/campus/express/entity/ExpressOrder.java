package com.campus.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄件单实体：学员登记，管理员录入运费并推进状态
 */
@Data
@TableName("express_order")
public class ExpressOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 寄件单号：S + 日期 + 随机6位 */
    private String orderNo;

    /** 寄件学员 id */
    private Long senderId;

    /** 寄件人姓名（登记时快照） */
    private String senderName;

    /** 寄件人手机号（登记时快照） */
    private String senderPhone;

    /** 收件人姓名 */
    private String receiverName;

    /** 收件人手机号 */
    private String receiverPhone;

    /** 目的地 */
    private String receiverAddress;

    /** 快递公司 */
    private String company;

    /** 重量（kg） */
    private BigDecimal weight;

    /** 运费（管理员录入，元） */
    private BigDecimal freight;

    /** 备注 */
    private String remark;

    /** 状态：0 已登记 / 1 已揽收 / 2 运输中 / 3 已签收 / 4 已取消 */
    private Integer status;

    /** 取消原因 */
    private String cancelReason;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
