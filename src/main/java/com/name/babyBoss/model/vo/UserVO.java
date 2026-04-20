package com.name.babyBoss.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private String id;
    private String username;
    private String phone;
    private String nickname;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}