package com.name.babyBoss.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 五行取名请求参数
 */
@Data
public class WuxingNamingRequest {
    private String surname;
    private Integer gender;
    private String birthDate;
    private LocalDateTime birthDateTime;
    private Integer count = 5;
    private Integer nameLength;  // 全名总字数：3=三个字, 4=四个字, 5=五个字
    
    /**
     * 获取出生日期时间
     * 如果 birthDateTime 为空，尝试从 birthDate 字符串解析
     */
    public LocalDateTime getBirthDateTime() {
        if (birthDateTime != null) {
            return birthDateTime;
        }
        if (birthDate != null && !birthDate.isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return LocalDateTime.parse(birthDate, formatter);
            } catch (Exception e) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    return LocalDateTime.parse(birthDate, formatter);
                } catch (Exception e2) {
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
                        return LocalDateTime.parse(birthDate, formatter);
                    } catch (Exception e3) {
                        return LocalDateTime.now();
                    }
                }
            }
        }
        return LocalDateTime.now();
    }
}