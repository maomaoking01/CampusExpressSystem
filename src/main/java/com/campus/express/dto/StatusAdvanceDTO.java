package com.campus.express.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端推进寄件状态请求
 */
@Data
public class StatusAdvanceDTO {

    /** 目标状态：1 已揽收 / 2 运输中 / 3 已签收 */
    @NotNull(message = "目标状态不能为空")
    private Integer toStatus;

    /** 备注（选填，如物流信息） */
    @Size(max = 200, message = "备注过长")
    private String remark;
}
