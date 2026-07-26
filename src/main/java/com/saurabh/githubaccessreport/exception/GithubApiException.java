package com.saurabh.githubaccessreport.exception;

import lombok.Getter;

@Getter
public class GithubApiException extends RuntimeException {

    private final int statusCode;

    public GithubApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public GithubApiException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }
}