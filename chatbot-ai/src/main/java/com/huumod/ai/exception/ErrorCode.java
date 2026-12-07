package com.huumod.ai.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum ErrorCode {

    UNCATEGORIZED_EXCEPTION(9999, "uncategory exception", HttpStatus.BAD_REQUEST),
    INVALID_KEY(1001, "invalid key", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(1002, "unauthorized", HttpStatus.UNAUTHORIZED),
    UNCATEGORIZED(9999, "uncategorized", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_NOT_EXISTS(1005, "user not exists", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "unauthenticated", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND(1007, "user not found", HttpStatus.NOT_FOUND),
    CONVERSATION_NOT_FOUND(1008, "conversation not found", HttpStatus.NOT_FOUND),
    AI_SERVICE_UNAVAILABLE(1015, "AI service is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE)
    ;

    private int code;
    private String message;
    private HttpStatusCode httpStatus;
}
