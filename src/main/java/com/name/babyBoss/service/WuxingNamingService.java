package com.name.babyBoss.service;

import com.name.babyBoss.model.dto.WuxingNamingRequest;
import com.name.babyBoss.model.vo.NamingResultVO;
import java.util.List;
import java.util.Map;

/**
 * 五行取名服务接口
 */
public interface WuxingNamingService {
    
    /**
     * 五行分析
     * 根据出生日期分析八字五行
     */
    Map<String, Object> analyzeWuxing(WuxingNamingRequest request);
    
    /**
     * 五行取名
     * 根据出生日期生成符合五行平衡的名字
     */
    List<NamingResultVO> generateNamesByWuxing(WuxingNamingRequest request);
    
    /**
     * 计算八字
     */
    String calculateBazi(String birthDate, Integer birthHour);
    
    /**
     * 分析五行
     */
    String analyzeWuxing(String gzYear, String gzMonth, String gzDay, String gzTime);
}