package edu.nxu.dorm.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.RestController;

/**
 * 全局异常处理：业务异常、@Valid 校验失败、请求体/参数格式错误、兜底。
 * 只作用于 @RestController（接口），不接管 Thymeleaf 页面控制器，否则页面异常会被写成 JSON。
 * HTTP 状态码统一 200，错误用业务码表达（与登录鉴权约定一致）。
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null
                ? "参数校验失败"
                : fieldError.getField() + " " + fieldError.getDefaultMessage();
        return Result.fail(400, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Result.fail(400, "参数格式错误：" + e.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        return Result.fail(400, "请求体不是合法的 JSON 或字段类型不匹配");
    }

    // 上传时表单字段名不是 file 会抛这个异常，明确回 400 比笼统的 500 好排查
    @ExceptionHandler(MissingServletRequestPartException.class)
    public Result<Void> handleMissingPart(MissingServletRequestPartException e) {
        return Result.fail(400, "缺少上传字段：" + e.getRequestPartName() + "（应为 file）");
    }

    // 请求不是 multipart/form-data（例如拿 JSON 硬调上传接口）时，Spring 抛的是这类异常，同样归到 400
    @ExceptionHandler({MultipartException.class, HttpMediaTypeNotSupportedException.class})
    public Result<Void> handleMultipart(Exception e) {
        return Result.fail(400, "上传请求格式错误：请使用 multipart/form-data，字段名 file");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("未捕获的异常", e);
        return Result.fail(500, "服务器内部错误");
    }
}
