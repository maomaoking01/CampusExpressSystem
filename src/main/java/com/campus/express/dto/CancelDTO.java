package com.campus.express.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 取消寄件请求（原因选填）
 */
@Data
public class CancelDTO {

    @Size(max = 200, message = "取消原因过长")
    private String reason;
}
