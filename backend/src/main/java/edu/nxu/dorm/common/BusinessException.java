package edu.nxu.dorm.common;

/**
 * 业务异常：Controller 里不写 try-catch，业务失败直接抛它，由 GlobalExceptionHandler 转成统一响应体。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
