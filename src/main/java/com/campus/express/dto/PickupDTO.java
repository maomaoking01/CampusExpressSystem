package com.campus.express.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 取件核验请求
 */
@Data
public class PickupDTO {

    /** 取件码 */
    @NotBlank(message = "请输入取件码")
    @Pattern(regexp = "\\d{6}", message = "取件码须为 6 位数字")
    private String pickupCode;

    /** 收件人手机号后 4 位 */
    @NotBlank(message = "请输入收件人手机号后 4 位")
    @Pattern(regexp = "\\d{4}", message = "手机号后 4 位格式不正确")
    private String phoneLast4;

    /** 是否代取：0 本人取件 / 1 代取 */
    @NotNull(message = "请选择本人取件或代取")
    private Integer isAgent;

    /** 代取人姓名（代取时必填） */
    @Size(max = 32, message = "代取人姓名过长")
    private String agentName;

    /** 代取人手机号（代取时必填） */
    private String agentPhone;

    /** 代取人与收件人关系（选填） */
    @Size(max = 32, message = "关系描述过长")
    private String agentRelation;
}
