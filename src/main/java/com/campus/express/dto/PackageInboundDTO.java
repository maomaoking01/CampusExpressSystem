package com.campus.express.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 包裹入库登记请求
 */
@Data
public class PackageInboundDTO {

    /** 快递单号 */
    @NotBlank(message = "快递单号不能为空")
    @Size(max = 32, message = "快递单号过长")
    private String expressNo;

    /** 快递公司 */
    @NotBlank(message = "快递公司不能为空")
    @Size(max = 32, message = "快递公司名称过长")
    private String company;

    /** 收件人姓名 */
    @NotBlank(message = "收件人姓名不能为空")
    @Size(max = 32, message = "收件人姓名过长")
    private String receiverName;

    /** 收件人手机号 */
    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "1\\d{10}", message = "收件人手机号格式不正确")
    private String receiverPhone;

    /** 收件人学号（选填，仅检索用） */
    @Pattern(regexp = "\\d{6,15}", message = "学号须为 6-15 位数字")
    private String receiverStudentNo;

    /** 货架号/格口编号 */
    @NotBlank(message = "货架号/格口不能为空")
    @Size(max = 32, message = "货架号/格口过长")
    private String shelfNo;
}
