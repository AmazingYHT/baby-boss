package com.name.babyBoss.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("naming_record")
public class NamingRecord {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 会话ID(关联naming_session) */
    private String sessionId;

    private String userId;
    private String childName;
    private String gender;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime birthDate;
    private String birthCalendar;
    private String bazi;
    private String wuxingResult;
    private String wuxingLack;
    private String nameSource;
    private String nameMeaning;
    private String nameCharDetails;
    private String nameWuxingSupplement;
    private String surnameWuxing;
    private Integer score;

    /** 是否已收藏: 0=未收藏(自动入库), 1=已收藏(手动收藏) */
    private Integer isFavorited;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    private LocalDateTime expireTime;
}
