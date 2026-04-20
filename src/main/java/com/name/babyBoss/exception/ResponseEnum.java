package com.name.babyBoss.exception;

import lombok.Getter;

/**
 * @author : huanghz
 */
@Getter
public enum ResponseEnum {
    SUCCESS(0, ""),
    ERROR(1, "系统错误"),
    NO_LOGIN(2, "用户未登录"),
    TIMEOUT(3, "请求超时"),
    ;
    private final Integer code;
    private final String msg;

    ResponseEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
