package com.honeytoolbox.common.error;

import com.honeytoolbox.common.api.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 将控制器抛出的异常转换成统一的 JSON 响应，避免异常细节直接暴露给调用方。 */
@RestControllerAdvice
public class ApiExceptionHandler {
    /** 参数校验错误属于客户端输入问题，因此返回 HTTP 400。 */
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(Exception exception) {
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, null, "请求参数不合法"));
    }

    /** Servlet 上传限制会先于应用服务触发，也统一转换为用户可理解的 400 响应。 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, null, "文件不能超过 20 MB"));
    }

    /** 应用用例主动拒绝的文件格式、大小等问题属于可理解的客户端错误。 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, null, exception.getMessage()));
    }

    /** 兜底处理未分类异常；客户端只收到稳定提示，不会看到内部异常内容。 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, null, "服务暂时不可用，请稍后重试"));
    }
}
