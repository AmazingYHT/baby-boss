package com.name.babyBoss.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 取名功能配置
 * 对应 application.yml 中 naming 节点
 */
@Data
@Component
@ConfigurationProperties(prefix = "naming")
public class NamingConfig {

    /** 取名记录过期月数 */
    private int recordExpireMonths = 3;

    /** 默认生成名字数量（姓氏取名、流行字取名） */
    private int defaultCount = 50;

    /** AI取名默认生成数量 */
    private int aiDefaultCount = 5;

    /** 五行取名默认生成数量 */
    private int wuxingDefaultCount = 50;
}
