package com.name.babyBoss.service;

import com.name.babyBoss.model.entity.PopularChar;
import java.util.List;
import java.util.Map;

public interface PopularCharService {
    List<PopularChar> getCharsByWuxing(String wuxing);
    List<PopularChar> getPopularChars(Integer year, Integer limit);

    // 新增方法
    List<Map<String, Object>> getPopularNames(Integer year, Integer limit);

    /**
     * 根据性别获取推荐字符
     */
    List<PopularChar> getCharsByGender(String gender, Integer limit);

    /**
     * 获取热度最高的字符
     */
    List<PopularChar> getTopPopularChars(Integer limit);
}
