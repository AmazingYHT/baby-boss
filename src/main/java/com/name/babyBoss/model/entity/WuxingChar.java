package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wuxing_char")
public class WuxingChar {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String charName;
    private String pinyin;
    private String wuxing;
    private String meaning;
    private String gender;
    private Integer popularity;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
