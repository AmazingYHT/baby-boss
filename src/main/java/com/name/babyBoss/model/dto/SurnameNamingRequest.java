package com.name.babyBoss.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 姓氏取名请求参数
 */
@Data
public class SurnameNamingRequest {
    @NotBlank(message = "姓氏不能为空")
    private String surname;
    
    private Integer gender;  // 1-男，2-女
    
    private Integer limit;
    private Integer nameLength;  // 全名总字数：3=三个字, 4=四个字, 5=五个字
}