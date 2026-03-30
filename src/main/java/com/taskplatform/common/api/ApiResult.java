package com.taskplatform.common.api;

import lombok.Data;

@Data
public class ApiResult<T> {
	private Integer code;
	private String message;
	private T data;

	public static <T> ApiResult<T> success() {
		ApiResult<T> result = new ApiResult<>();
		result.setCode(200);
		result.setMessage("success");
		return result;
	}

	public static <T> ApiResult<T> success(T data) {
		ApiResult<T> result = new ApiResult<>();
		result.setCode(200);
		result.setMessage("success");
		result.setData(data);
		return result;
	}

	public static <T> ApiResult<T> success(String message, T data) {
		ApiResult<T> result = new ApiResult<>();
		result.setCode(200);
		result.setMessage(message);
		result.setData(data);
		return result;
	}

	public static <T> ApiResult<T> error(String message) {
		ApiResult<T> result = new ApiResult<>();
		result.setCode(500);
		result.setMessage(message);
		return result;
	}
}
