package com.crossai.common.exception;

public class QuotaExceededException extends BusinessException {
    public QuotaExceededException(String message) {
        super(1001, message);
    }
}
