package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("surname_name")
public class SurnameName {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    
    private String surname;
    private String nameChar;
    private String pinyin;
    private String wuxing;
    private String meaning;
    private String gender;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
