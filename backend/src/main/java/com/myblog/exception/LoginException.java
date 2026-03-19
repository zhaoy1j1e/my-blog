package com.myblog.exception;

import lombok.Getter;

@Getter
public class LoginException extends Exception {

    private final int code;

    public LoginException(String message, int code) {
        super(message);
        this.code = code;
    }
}
