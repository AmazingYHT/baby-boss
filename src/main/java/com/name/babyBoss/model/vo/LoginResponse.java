package com.name.babyBoss.model.vo;

import lombok.Data;

/**
 * 登录响应对象
 * 包含 token 和用户信息
 */
@Data
public class LoginResponse {
    private String token;
    private UserVO user;

    public LoginResponse() {
    }

    public LoginResponse(String token, UserVO user) {
        this.token = token;
        this.user = user;
    }
}