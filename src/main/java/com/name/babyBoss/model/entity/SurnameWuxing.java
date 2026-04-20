package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 姓氏五行属性实体
 * 存储姓氏的五行属性、笔画数、来源等信息
 */
@Data
@TableName("surname_wuxing")
public class SurnameWuxing {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    
    private String surname;
    private String wuxing;
    private Integer strokeCount;
    private String pinyin;
    private String origin;
    private String meaning;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}