package com.name.babyBoss.model.vo;

import lombok.Data;

/**
 * 取名结果VO
 */
@Data
public class NamingResultVO {
    private String childName;
    private Integer gender;  // 1-男，2-女
    private String birthDate;
    private String birthCalendar;
    private String bazi;
    private String wuxingResult;
    private String wuxingLack;
    private String nameSource;
    private String nameMeaning;
    private Integer score;

    /** 五行详细解释 */
    private String wuxingExplanation;
    /** 名字五行补全说明 */
    private String nameWuxingSupplement;
    /** 姓氏五行属性 */
    private String surnameWuxing;
    /** 名字各字的五行属性，JSON格式如 [{"char":"铭","wuxing":"金","isSupplement":true}] */
    private String nameCharDetails;
}
