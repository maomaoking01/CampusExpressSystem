package com.campus.express.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端完善寄件单信息请求（重量 / 运费 / 备注，均可选传）
 */
@Data
public class ExpressUpdateDTO {

    @DecimalMin(value = "0.01", message = "重量至少 0.01 kg")
    @DecimalMax(value = "999.99", message = "重量超出范围")
    @Digits(integer = 3, fraction = 2, message = "重量格式不正确")
    private BigDecimal weight;

    /** 运费（元），由工作人员录入 */
    @DecimalMin(value = "0.00", message = "运费不能为负数")
    @Digits(integer = 6, fraction = 2, message = "运费格式不正确")
    private BigDecimal freight;

    @Size(max = 200, message = "备注过长")
    private String remark;
}
