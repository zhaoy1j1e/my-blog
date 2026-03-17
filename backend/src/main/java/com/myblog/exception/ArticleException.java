package com.myblog.exception;

import lombok.Getter;

public class ArticleException extends Exception {

    @Getter
    private final int code;

    public ArticleException(String message, int code) {
        super(message);
        this.code = code;
    }
}
