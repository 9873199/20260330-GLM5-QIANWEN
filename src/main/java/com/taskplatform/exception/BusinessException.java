package com.taskplatform.exception;

public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private Integer code;

	public BusinessException(String message) {
		super(message);
		this.code = 500;
	}

	public Integer getCode() {
		return code;
	}
}