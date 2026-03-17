package com.myblog.exception;

import lombok.Getter;

public class FileDownloadException extends RuntimeException {
    @Getter
    private int statusCode;

    public FileDownloadException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}
