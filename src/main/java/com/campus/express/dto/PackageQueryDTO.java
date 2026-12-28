package com.campus.express.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 包裹查询请求（GET 查询参数绑定）
 */
@Data
public class PackageQueryDTO {

    /** 快递单号（模糊） */
    private String expressNo;

    /** 收件人手机号（模糊） */
    private String receiverPhone;

    /** 收件人姓名（模糊） */
    private String receiverName;

    /** 取件码（精确） */
    private String pickupCode;

    /** 状态：0 待取 / 1 已取，空 = 全部 */
    private Integer status;

    /** 入库起始日期（含当天） */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    /** 入库截止日期（含当天） */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    /** 仅看超期未取：1 = 是 */
    private Integer overdueOnly;

    private Long pageNum = 1L;
    private Long pageSize = 10L;
}
