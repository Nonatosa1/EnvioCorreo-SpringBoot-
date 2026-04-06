package com.PFGym.gym.Exception;

public class EmailDispatchException extends BusinessException {

    public EmailDispatchException(String message) {
        super(message);
    }

    public EmailDispatchException(String message, Throwable cause) {
        super(message, cause);
    }
}