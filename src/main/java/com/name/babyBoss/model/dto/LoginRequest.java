package com.name.babyBoss.model.dto;

import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class LoginRequest {
    private String username;
    private String phone;
    // 密码字段，当前登录逻辑为自动注册模式（未做密码校验），
    // 后续如需启用密码认证，请在 UserService.loginOrRegister 中增加密码校验逻辑
    private String password;
}