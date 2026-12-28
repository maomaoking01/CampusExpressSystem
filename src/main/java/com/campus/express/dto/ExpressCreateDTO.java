package com.campus.express.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 学员寄件登记请求
 */
@Data
public class ExpressCreateDTO {

    /** 收件人姓名 */
    @NotBlank(message = "收件人姓名不能为空")
    @Size(max = 32, message = "收件人姓名过长")
    private String receiverName;

    /** 收件人手机号 */
    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "1\\d{10}", message = "收件人手机号格式不正确")
    private String receiverPhone;

    /** 目的地 */
    @NotBlank(message = "目的地不能为空")
    @Size(max = 200, message = "目的地过长")
    private String receiverAddress;

    /** 快递公司 */
    @NotBlank(message = "快递公司不能为空")
    @Size(max = 32, message = "快递公司名称过长")
    private String company;

    /** 重量（kg） */
    @NotNull(message = "重量不能为空")
    @DecimalMin(value = "0.01", message = "重量至少 0.01 kg")
    @DecimalMax(value = "999.99", message = "重量超出范围")
    @Digits(integer = 3, fraction = 2, message = "重量格式不正确")
    private BigDecimal weight;

    /** 备注（选填） */
    @Size(max = 200, message = "备注过长")
    private String remark;
}
