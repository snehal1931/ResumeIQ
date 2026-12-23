package com.resumeiq.exception;

public class NlpServiceException extends RuntimeException {
    public NlpServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
