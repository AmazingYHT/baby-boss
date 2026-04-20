package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("popular_char")
public class PopularChar {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String charName;
    private String pinyin;
    private String meaning;
    private String gender;
    private Integer popularity;
    private Integer year;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
