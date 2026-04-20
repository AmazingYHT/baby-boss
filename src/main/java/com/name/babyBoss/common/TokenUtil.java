package com.name.babyBoss.common;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Token 工具类
 * 使用 Redis 管理 token 与 userId 的映射关系，支持服务重启后 token 仍然有效
 */
@Component
public class TokenUtil {

    private static final String TOKEN_PREFIX = "user:token:";
    private static final long TOKEN_EXPIRE_HOURS = 24;

    private static StringRedisTemplate redisTemplate;

    public TokenUtil(StringRedisTemplate redisTemplate) {
        TokenUtil.redisTemplate = redisTemplate;
    }

    /**
     * 保存 token 与 userId 的映射
     */
    public static void put(String token, String userId) {
        redisTemplate.opsForValue().set(TOKEN_PREFIX + token, userId, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 根据 token 获取 userId
     */
    public static String getUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
    }

    /**
     * 移除 token
     */
    public static void remove(String token) {
        if (token != null) {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            redisTemplate.delete(TOKEN_PREFIX + token);
        }
    }

    /**
     * 刷新 token 过期时间（每次有效请求自动续期）
     */
    public static void refresh(String token) {
        if (token == null || token.isEmpty()) return;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String key = TOKEN_PREFIX + token;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.expire(key, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        }
    }
}
