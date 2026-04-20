package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 取名会话记录
 * 每次取名生成多个名字，合并为一条会话记录
 */
@Data
@TableName("naming_session")
public class NamingSession {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 用户ID */
    private String userId;

    /** 姓氏 */
    private String surname;

    /** 性别: 男/女 */
    private String gender;

    /** 出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime birthDate;

    /** 取名方式: wuxing/ai/surname/popular */
    private String nameSource;

    /** 生成的名字数量 */
    private Integer nameCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 过期时间 */
    private LocalDateTime expireTime;
}
