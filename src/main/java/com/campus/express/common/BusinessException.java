package com.campus.express.common;

import lombok.Getter;

/**
 * 业务异常：中断流程并向客户端返回友好的中文提示
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
