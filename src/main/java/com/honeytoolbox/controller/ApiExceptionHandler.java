package com.honeytoolbox.controller;

import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.util.BusinessException;

import java.util.Optional;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** 将控制器抛出的异常转换成统一 JSON 响应，避免异常细节直接暴露给调用方。 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    /** 参数校验错误属于客户端输入问题，因此返回 HTTP 400。 */
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<CommonResult<Void>> handleValidation(Exception exception) {
        String message = resolveValidationMessage(exception);
        log.warn("[API 参数校验]，请求参数不合法，异常类型: {}，提示: {}",
                exception.getClass().getSimpleName(), message);
        return ResponseEntity.badRequest().body(CommonResult.fail(message));
    }

    /**
     * 仅向客户端返回代码中声明的首条校验提示，避免把请求值或对象完整信息写入日志及响应。
     * 若校验框架没有提供提示，则退回统一的安全文案。
     */
    private String resolveValidationMessage(Exception exception) {
        if (exception instanceof MethodArgumentNotValidException invalidException) {
            Optional<String> message = invalidException.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .filter(value -> value != null && !value.isBlank())
                    .findFirst();
            return message.orElse("请求参数不合法");
        }
        if (exception instanceof ConstraintViolationException violationException) {
            Optional<String> message = violationException.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .filter(value -> value != null && !value.isBlank())
                    .findFirst();
            return message.orElse("请求参数不合法");
        }
        return "请求参数不合法";
    }

    /** Servlet 上传限制会先于应用服务触发，也统一转换为用户可理解的 400 响应。 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<CommonResult<Void>> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
        log.warn("[文件上传]，请求超过 multipart 大小上限");
        return ResponseEntity.badRequest().body(CommonResult.fail("文件不能超过 20 MB"));
    }

    /** 应用主动拒绝的文件格式或大小等问题使用统一业务异常响应。 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<CommonResult<Void>> handleBusiness(BusinessException exception) {
        HttpStatusCode status = HttpStatusCode.valueOf(exception.getCode());
        if (status.is5xxServerError()) {
            log.error("[业务异常]，业务处理失败，错误码: {}", exception.getCode(), exception);
        } else {
            log.warn("[业务异常]，请求被拒绝，错误码: {}，原因: {}", exception.getCode(), exception.getMessage());
        }
        return ResponseEntity.status(status).body(CommonResult.fail(exception.getMessage()));
    }

    /** 保留对 Spring 参数绑定异常的 400 兼容处理，不在日志或响应中输出请求正文。 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<CommonResult<Void>> handleBadRequest(IllegalArgumentException exception) {
        log.warn("[API 参数绑定]，请求参数无法绑定，异常类型: {}", exception.getClass().getSimpleName());
        return ResponseEntity.badRequest().body(CommonResult.fail("请求参数不合法"));
    }

    /** 兜底处理未分类异常；记录完整堆栈，但客户端只收到稳定提示。 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResult<Void>> handleUnexpected(Exception exception) {
        log.error("[API 异常处理]，未分类服务异常", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CommonResult.fail("服务暂时不可用，请稍后重试"));
    }
}
