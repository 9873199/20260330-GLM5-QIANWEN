package com.taskplatform.exception;

import com.taskplatform.common.api.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(BusinessException.class)
	public ApiResult<Void> handleBusinessException(BusinessException e) {
		log.error("业务异常: {}", e.getMessage());
		log.error("{}", e);
		return ApiResult.error(e.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ApiResult<Void> handleValidationException(MethodArgumentNotValidException e) {
		String message = e.getBindingResult().getFieldErrors().stream().map(error -> error.getDefaultMessage())
				.findFirst().orElse("参数验证失败");
		return ApiResult.error(message);
	}

	@ExceptionHandler(Exception.class)
	public ApiResult<Void> handleException(Exception e) {
		log.error("系统异常: ", e);
		return ApiResult.error("系统繁忙，请稍后重试");
	}
}