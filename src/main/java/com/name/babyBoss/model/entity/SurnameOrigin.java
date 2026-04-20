package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("surname_origin")
public class SurnameOrigin {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String surname;
    private String pinyin;
    private Integer strokeCount;
    private String origin;
    private String meaning;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
