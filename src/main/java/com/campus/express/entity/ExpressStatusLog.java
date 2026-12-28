package com.campus.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 寄件状态流转记录实体：每次状态变更写一条，学员端时间线展示
 */
@Data
@TableName("express_status_log")
public class ExpressStatusLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 寄件单 id */
    private Long orderId;

    /** 原状态（登记时为 NULL） */
    private Integer fromStatus;

    /** 目标状态 */
    private Integer toStatus;

    /** 操作人 id */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 备注 */
    private String remark;

    /** 流转时间 */
    private LocalDateTime createTime;
}
