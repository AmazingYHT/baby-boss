package com.name.babyBoss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.name.babyBoss.config.NamingConfig;
import com.name.babyBoss.dao.PopularCharMapper;
import com.name.babyBoss.model.entity.PopularChar;
import com.name.babyBoss.service.PopularCharService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流行字库服务实现类
 * 提供流行字查询功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PopularCharServiceImpl implements PopularCharService {
    
    private final PopularCharMapper popularCharMapper;
    private final NamingConfig namingConfig;

    @Cacheable(value = "popular_char", key = "'all'")
    public List<PopularChar> getCachedAllPopularChars() {
        LambdaQueryWrapper<PopularChar> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PopularChar::getPopularity);
        return popularCharMapper.selectList(wrapper);
    }

    /**
     * 根据五行获取字库
     * 
     * @param wuxing 五行属性（金、木、水、火、土）
     * @return 符合五行属性的字符列表
     */
    @Override
    public List<PopularChar> getCharsByWuxing(String wuxing) {
        // 流行字库已不包含五行属性，此方法返回空列表
        // 五行相关查询请使用 WuxingCharMapper
        log.warn("流行字库不支持五行查询，请使用五行取名词库");
        return List.of();
    }

    /**
     * 获取流行字符列表
     * 
     * @param year 年份（可选，用于筛选特定年份的流行字）
     * @param limit 返回数量限制
     * @return 流行字符列表
     */
    @Override
    public List<PopularChar> getPopularChars(Integer year, Integer limit) {
        int queryLimit = limit != null && limit > 0 ? limit : namingConfig.getDefaultCount();

        // 从缓存获取全部流行字，然后在内存中过滤和分页
        List<PopularChar> allChars = getCachedAllPopularChars();
        if (allChars == null || allChars.isEmpty()) {
            return List.of();
        }

        return allChars.stream().limit(queryLimit).toList();
    }

    /**
     * 获取流行名字列表
     * 返回格式化的名字数据，包含字符、拼音、五行、含义等信息
     * 
     * @param year 年份（可选，用于筛选特定年份的流行名字）
     * @param limit 返回数量限制
     * @return 流行名字列表，每个元素为包含名字详细信息的Map
     */
    @Override
    public List<Map<String, Object>> getPopularNames(Integer year, Integer limit) {
        // 设置查询数量限制
        int queryLimit = limit != null && limit > 0 ? limit : 20;
        
        // 构建查询条件
        LambdaQueryWrapper<PopularChar> wrapper = new LambdaQueryWrapper<>();
        
        // 按热度降序排列
        wrapper.orderByDesc(PopularChar::getPopularity);
        
        // 限制返回数量
        wrapper.last("LIMIT " + queryLimit);
        
        // 查询流行字符
        List<PopularChar> chars = popularCharMapper.selectList(wrapper);
        
        // 转换为Map格式返回
        List<Map<String, Object>> result = new ArrayList<>();
        if (chars != null) {
            for (PopularChar charData : chars) {
                Map<String, Object> nameMap = new HashMap<>();
                nameMap.put("id", charData.getId());
                nameMap.put("charName", charData.getCharName());
                nameMap.put("pinyin", charData.getPinyin());
                nameMap.put("meaning", charData.getMeaning());
                nameMap.put("gender", charData.getGender());
                nameMap.put("popularity", charData.getPopularity());
                nameMap.put("year", year); // 返回请求的年份参数
                result.add(nameMap);
            }
        }
        
        return result;
    }
    
    /**
     * 根据性别获取推荐字符
     * 
     * @param gender 性别（male/female）
     * @param limit 返回数量限制
     * @return 推荐字符列表
     */
    @Override
    public List<PopularChar> getCharsByGender(String gender, Integer limit) {
        if (!StringUtils.hasText(gender)) {
            return getPopularChars(null, limit);
        }
        
        List<PopularChar> chars = popularCharMapper.selectByGender(gender);
        if (chars == null || chars.isEmpty()) {
            return getPopularChars(null, limit);
        }
        
        int queryLimit = limit != null && limit > 0 ? limit : namingConfig.getDefaultCount();
        return chars.stream().limit(queryLimit).toList();
    }
    
    /**
     * 获取热度最高的字符
     * 
     * @param limit 返回数量限制
     * @return 热度最高的字符列表
     */
    @Override
    public List<PopularChar> getTopPopularChars(Integer limit) {
        int queryLimit = limit != null && limit > 0 ? limit : 20;
        return popularCharMapper.selectTopByPopularity(queryLimit);
    }
}
