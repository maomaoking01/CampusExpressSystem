package com.campus.express.common;

import lombok.Data;

/**
 * 统一响应结构：{ code, message, data }
 * code = 0 表示成功，非 0 表示失败
 */
@Data
public class Result<T> {

    /** 成功码 */
    public static final int CODE_SUCCESS = 0;

    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = CODE_SUCCESS;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> fail(String message) {
        return fail(400, message);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }
}
