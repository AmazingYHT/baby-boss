package com.name.babyBoss.service;

import com.name.babyBoss.model.dto.AiNamingRequest;
import com.name.babyBoss.model.vo.NamingResultVO;
import java.util.List;
import java.util.Map;

public interface AiNamingService {
    List<NamingResultVO> generateNamesByAi(AiNamingRequest request);
    
    /**
     * 使用AI分析名字
     * 分析名字的来源、出处、寓意、五行等信息
     * 
     * @param surname 姓氏
     * @param name 名字（不含姓氏）
     * @return 分析结果
     */
    Map<String, Object> analyzeNameByAi(String surname, String name);
}