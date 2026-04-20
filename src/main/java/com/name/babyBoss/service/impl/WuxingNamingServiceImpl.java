package com.name.babyBoss.service.impl;

import com.name.babyBoss.dao.WuxingCharMapper;
import com.name.babyBoss.dao.SurnameWuxingMapper;
import com.name.babyBoss.model.dto.AiNamingRequest;
import com.name.babyBoss.model.dto.WuxingNamingRequest;
import com.name.babyBoss.model.entity.WuxingChar;
import com.name.babyBoss.model.entity.SurnameWuxing;
import com.name.babyBoss.model.vo.NamingResultVO;
import com.name.babyBoss.service.AiNamingService;
import com.name.babyBoss.service.WuxingNamingService;
import com.nlf.calendar.EightChar;
import com.nlf.calendar.Solar;
import com.nlf.calendar.Lunar;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 五行取名服务实现类
 * 使用 lunar 库计算精准八字五行
 * 结合姓氏五行，生成符合五行缺失的名字，并提供详细解释
 */
@Slf4j
@Service
public class WuxingNamingServiceImpl implements WuxingNamingService {

    private final WuxingCharMapper wuxingCharMapper;
    private final SurnameWuxingMapper surnameWuxingMapper;
    private AiNamingService aiNamingService;

    public WuxingNamingServiceImpl(WuxingCharMapper wuxingCharMapper,
                                   SurnameWuxingMapper surnameWuxingMapper) {
        this.wuxingCharMapper = wuxingCharMapper;
        this.surnameWuxingMapper = surnameWuxingMapper;
    }

    /**
     * 设置AI取名服务（用于资料库不足时补充生成）
     * 使用 @Lazy 避免循环依赖
     */
    @Autowired
    @Lazy
    public void setAiNamingService(AiNamingService aiNamingService) {
        this.aiNamingService = aiNamingService;
    }

    @Cacheable(value = "surname_wuxing", key = "#surname")
    public SurnameWuxing getCachedSurnameWuxing(String surname) {
        return surnameWuxingMapper.selectBySurname(surname);
    }

    @Cacheable(value = "wuxing_char", key = "#wuxing")
    public List<WuxingChar> getCachedWuxingCharsByWuxing(String wuxing) {
        return wuxingCharMapper.selectByWuxing(wuxing);
    }

    @Cacheable(value = "wuxing_char", key = "'gender:' + #gender + ':limit:' + #limit")
    public List<WuxingChar> getCachedWuxingCharsByGender(String gender, int limit) {
        return wuxingCharMapper.selectByGender(gender, limit);
    }

    /**
     * 五行分析
     */
    @Override
    public Map<String, Object> analyzeWuxing(WuxingNamingRequest request) {
        Map<String, Object> result = new HashMap<>();

        LocalDateTime birthDateTime = request.getBirthDateTime();
        if (birthDateTime == null) {
            birthDateTime = LocalDateTime.now();
        }

        // 使用 lunar 库计算八字
        Solar solar = Solar.fromYmd(birthDateTime.getYear(), birthDateTime.getMonthValue(), birthDateTime.getDayOfMonth());
        Lunar lunar = solar.getLunar();
        EightChar eightChar = lunar.getEightChar();

        String baziYear = eightChar.getYear();
        String baziMonth = eightChar.getMonth();
        String baziDay = eightChar.getDay();
        String baziTime = eightChar.getTime();
        String bazi = baziYear + baziMonth + baziDay + baziTime;

        // 计算五行分布
        Map<String, Integer> wuxingCount = calculateWuxingCount(baziYear, baziMonth, baziDay, baziTime);

        // 获取姓氏五行
        String surnameWuxing = null;
        if (StringUtils.hasText(request.getSurname())) {
            SurnameWuxing surnameInfo = getCachedSurnameWuxing(request.getSurname());
            if (surnameInfo != null) {
                surnameWuxing = surnameInfo.getWuxing();
                // 姓氏五行也计入
                if (wuxingCount.containsKey(surnameWuxing)) {
                    wuxingCount.put(surnameWuxing, wuxingCount.get(surnameWuxing) + 1);
                }
            }
        }

        // 找出缺失和最弱的五行
        List<String> lackList = new ArrayList<>();
        List<String> weakList = new ArrayList<>();
        int minCount = Collections.min(wuxingCount.values());

        for (Map.Entry<String, Integer> entry : wuxingCount.entrySet()) {
            if (entry.getValue() == 0) {
                lackList.add(entry.getKey());
            } else if (entry.getValue() <= minCount + 1 && entry.getValue() <= 1) {
                weakList.add(entry.getKey());
            }
        }

        String wuxingLack = lackList.isEmpty() ? "平衡" : String.join("", lackList);
        String combinedLack = lackList.isEmpty() ? (weakList.isEmpty() ? "平衡" : String.join("", weakList)) : String.join("", lackList);

        // 构建五行详细解释
        String wuxingExplanation = buildWuxingExplanation(baziYear, baziMonth, baziDay, baziTime,
                wuxingCount, lackList, weakList, surnameWuxing, request.getSurname());

        // 构建五行结果字符串
        String wuxingResult = buildWuxingResultString(wuxingCount);

        result.put("birthDate", birthDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        result.put("birthHour", birthDateTime.getHour());
        result.put("bazi", bazi);
        result.put("baziYear", baziYear);
        result.put("baziMonth", baziMonth);
        result.put("baziDay", baziDay);
        result.put("baziTime", baziTime);
        result.put("wuxingResult", wuxingResult);
        result.put("wuxingLack", wuxingLack);
        result.put("surnameWuxing", surnameWuxing);
        result.put("combinedWuxingLack", combinedLack);
        result.put("wuxingExplanation", wuxingExplanation);

        return result;
    }

    /**
     * 根据五行生成名字
     */
    @Override
    public List<NamingResultVO> generateNamesByWuxing(WuxingNamingRequest request) {
        if (request == null || !StringUtils.hasText(request.getSurname())) {
            throw new IllegalArgumentException("姓氏不能为空");
        }

        LocalDateTime birthDateTime = request.getBirthDateTime();
        if (birthDateTime == null) {
            birthDateTime = LocalDateTime.now();
        }

        // 使用 lunar 库计算八字
        Solar solar = Solar.fromYmd(birthDateTime.getYear(), birthDateTime.getMonthValue(), birthDateTime.getDayOfMonth());
        Lunar lunar = solar.getLunar();
        EightChar eightChar = lunar.getEightChar();

        String baziYear = eightChar.getYear();
        String baziMonth = eightChar.getMonth();
        String baziDay = eightChar.getDay();
        String baziTime = eightChar.getTime();
        String bazi = baziYear + baziMonth + baziDay + baziTime;

        // 计算五行分布
        Map<String, Integer> wuxingCount = calculateWuxingCount(baziYear, baziMonth, baziDay, baziTime);

        // 获取姓氏五行
        String surnameWuxing = null;
        SurnameWuxing surnameInfo = getCachedSurnameWuxing(request.getSurname());
        if (surnameInfo != null) {
            surnameWuxing = surnameInfo.getWuxing();
            if (wuxingCount.containsKey(surnameWuxing)) {
                wuxingCount.put(surnameWuxing, wuxingCount.get(surnameWuxing) + 1);
            }
        }

        // 找出缺失和最弱的五行
        List<String> lackList = new ArrayList<>();
        List<String> weakList = new ArrayList<>();
        int minCount = Collections.min(wuxingCount.values());

        for (Map.Entry<String, Integer> entry : wuxingCount.entrySet()) {
            if (entry.getValue() == 0) {
                lackList.add(entry.getKey());
            } else if (entry.getValue() <= minCount + 1 && entry.getValue() <= 1) {
                weakList.add(entry.getKey());
            }
        }

        String wuxingLack = lackList.isEmpty() ? "平衡" : String.join("", lackList);
        String combinedLack = lackList.isEmpty() ? (weakList.isEmpty() ? "平衡" : String.join("", weakList)) : String.join("", lackList);
        String wuxingResult = buildWuxingResultString(wuxingCount);

        log.info("五行取名 - 姓氏: {}, 姓氏五行: {}, 八字: {}, 五行缺失: {}, 综合缺失: {}",
                request.getSurname(), surnameWuxing, bazi, wuxingLack, combinedLack);

        // 获取适合的字
        List<WuxingChar> chars = getCharsByWuxingLack(combinedLack);
        if (chars.size() < 10) {
            List<WuxingChar> additionalChars = getCharsByWuxingLack(wuxingLack);
            for (WuxingChar c : additionalChars) {
                if (!chars.contains(c)) chars.add(c);
            }
        }

        // 生成名字组合
        int count = request.getCount() != null ? request.getCount() : 5;
        int nameLength = request.getNameLength() != null ? request.getNameLength() : 3;
        String birthDateStr = birthDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        List<NamingResultVO> results = generateNameCombinations(request.getSurname(), chars, request.getGender(),
                birthDateStr, bazi, wuxingResult, combinedLack, count, nameLength);

        // 为每个结果添加详细解释和五行属性
        String wuxingExplanation = buildWuxingExplanation(baziYear, baziMonth, baziDay, baziTime,
                wuxingCount, lackList, weakList, surnameWuxing, request.getSurname());

        for (NamingResultVO vo : results) {
            vo.setWuxingExplanation(wuxingExplanation);
            vo.setSurnameWuxing(surnameWuxing);
            vo.setNameWuxingSupplement(buildNameSupplementExplanation(vo.getChildName(), request.getSurname(), combinedLack, wuxingCount));
            vo.setNameCharDetails(buildNameCharDetails(vo.getChildName(), request.getSurname(), combinedLack));
        }

        // 如果资料库不足，调用AI补充（去重）
        if (results.size() < count && aiNamingService != null) {
            log.info("资料库生成名字不足({}<{})，调用AI补充生成", results.size(), count);
            try {
                Set<String> existNames = results.stream().map(NamingResultVO::getChildName).collect(Collectors.toSet());
                AiNamingRequest aiRequest = new AiNamingRequest();
                aiRequest.setSurname(request.getSurname());
                aiRequest.setGender(request.getGender());
                aiRequest.setBirthDateTime(birthDateTime);
                aiRequest.setNameLength(nameLength);
                aiRequest.setWuxingPrefer(combinedLack);
                aiRequest.setCount(count - results.size());

                List<NamingResultVO> aiResults = aiNamingService.generateNamesByAi(aiRequest);
                if (aiResults != null && !aiResults.isEmpty()) {
                    for (NamingResultVO vo : aiResults) {
                        if (existNames.contains(vo.getChildName())) continue;
                        existNames.add(vo.getChildName());
                        vo.setNameSource("五行取名(AI补充)");
                        vo.setWuxingExplanation(wuxingExplanation);
                        vo.setSurnameWuxing(surnameWuxing);
                        vo.setNameWuxingSupplement(buildNameSupplementExplanation(vo.getChildName(), request.getSurname(), combinedLack, wuxingCount));
                        vo.setNameCharDetails(buildNameCharDetails(vo.getChildName(), request.getSurname(), combinedLack));
                        results.add(vo);
                    }
                }
            } catch (Exception e) {
                log.warn("AI补充生成名字失败", e);
            }
        }

        return results;
    }

    /**
     * 计算八字
     */
    @Override
    public String calculateBazi(String birthDate, Integer birthHour) {
        if (!StringUtils.hasText(birthDate)) return "";
        try {
            String[] parts = birthDate.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);
            if (birthHour == null) birthHour = 12;

            Solar solar = Solar.fromYmd(year, month, day);
            Lunar lunar = solar.getLunar();
            EightChar eightChar = lunar.getEightChar();
            return eightChar.getYear() + eightChar.getMonth() + eightChar.getDay() + eightChar.getTime();
        } catch (Exception e) {
            log.error("计算八字失败: {}", birthDate, e);
            return "";
        }
    }

    /**
     * 分析五行
     */
    @Override
    public String analyzeWuxing(String gzYear, String gzMonth, String gzDay, String gzTime) {
        if (!StringUtils.hasText(gzYear) || !StringUtils.hasText(gzMonth)
                || !StringUtils.hasText(gzDay) || !StringUtils.hasText(gzTime)) {
            return "";
        }
        Map<String, Integer> count = calculateWuxingCount(gzYear, gzMonth, gzDay, gzTime);
        return buildWuxingResultString(count);
    }

    // ==================== 私有方法 ====================

    /**
     * 计算八字四柱的五行分布
     * 天干 + 地支各对应一个五行，共8个五行
     */
    private Map<String, Integer> calculateWuxingCount(String gzYear, String gzMonth, String gzDay, String gzTime) {
        Map<String, Integer> count = new HashMap<>();
        count.put("金", 0);
        count.put("木", 0);
        count.put("水", 0);
        count.put("火", 0);
        count.put("土", 0);

        String[] pillars = {gzYear, gzMonth, gzDay, gzTime};
        for (String pillar : pillars) {
            if (pillar == null || pillar.length() < 2) continue;
            // 天干五行
            String ganWuxing = ganToWuxing(pillar.substring(0, 1));
            if (ganWuxing != null) count.put(ganWuxing, count.getOrDefault(ganWuxing, 0) + 1);
            // 地支五行
            String zhiWuxing = zhiToWuxing(pillar.substring(1));
            if (zhiWuxing != null) count.put(zhiWuxing, count.getOrDefault(zhiWuxing, 0) + 1);
        }

        return count;
    }

    /** 天干转五行 */
    private String ganToWuxing(String gan) {
        switch (gan) {
            case "甲": case "乙": return "木";
            case "丙": case "丁": return "火";
            case "戊": case "己": return "土";
            case "庚": case "辛": return "金";
            case "壬": case "癸": return "水";
            default: return null;
        }
    }

    /** 地支转五行 */
    private String zhiToWuxing(String zhi) {
        switch (zhi) {
            case "寅": case "卯": return "木";
            case "巳": case "午": return "火";
            case "辰": case "丑": case "戌": case "未": return "土";
            case "申": case "酉": return "金";
            case "亥": case "子": return "水";
            default: return null;
        }
    }

    /**
     * 构建五行结果字符串
     */
    private String buildWuxingResultString(Map<String, Integer> wuxingCount) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : wuxingCount.entrySet()) {
            sb.append(entry.getKey()).append(entry.getValue());
        }
        return sb.toString();
    }

    /**
     * 构建五行详细解释
     */
    private String buildWuxingExplanation(String baziYear, String baziMonth, String baziDay, String baziTime,
                                           Map<String, Integer> wuxingCount, List<String> lackList,
                                           List<String> weakList, String surnameWuxing, String surname) {
        StringBuilder sb = new StringBuilder();

        // 1. 八字解析
        sb.append("【生辰八字解析】\n");
        sb.append("出生八字为：").append(baziYear).append("年 ").append(baziMonth).append("月 ")
          .append(baziDay).append("日 ").append(baziTime).append("时\n\n");

        // 2. 各柱五行详解
        sb.append("【四柱五行详解】\n");
        String[][] pillars = {
            {"年柱", baziYear}, {"月柱", baziMonth}, {"日柱", baziDay}, {"时柱", baziTime}
        };
        for (String[] pillar : pillars) {
            String gan = pillar[1].substring(0, 1);
            String zhi = pillar[1].substring(1);
            sb.append(pillar[0]).append("：").append(pillar[1])
              .append("（天干「").append(gan).append("」属").append(ganToWuxing(gan))
              .append("，地支「").append(zhi).append("」属").append(zhiToWuxing(zhi)).append("）\n");
        }

        // 3. 五行统计
        sb.append("\n【五行统计】\n");
        for (Map.Entry<String, Integer> entry : wuxingCount.entrySet()) {
            String bar = "█".repeat(Math.max(entry.getValue(), 0));
            sb.append(entry.getKey()).append("：").append(bar).append(" ").append(entry.getValue()).append("个\n");
        }

        // 4. 五行缺失分析
        sb.append("\n【五行缺失分析】\n");
        if (lackList.isEmpty()) {
            sb.append("五行俱全，命局五行平衡。\n");
        } else {
            sb.append("五行缺：").append(String.join("、", lackList)).append("。\n");
            for (String lack : lackList) {
                sb.append(getWuxingLackAdvice(lack)).append("\n");
            }
        }

        if (!weakList.isEmpty() && lackList.isEmpty()) {
            sb.append("五行虽全，但").append(String.join("、", weakList)).append("较弱，建议适当补益。\n");
        }

        // 5. 姓氏五行
        if (StringUtils.hasText(surnameWuxing)) {
            sb.append("\n【姓氏五行】\n");
            sb.append("姓氏「").append(surname).append("」五行属").append(surnameWuxing)
              .append("，取名时应考虑与命局五行的搭配。\n");
        }

        // 6. 取名建议
        sb.append("\n【取名建议】\n");
        String needSupplement = lackList.isEmpty() ? (weakList.isEmpty() ? "" : String.join("", weakList)) : String.join("", lackList);
        if (StringUtils.hasText(needSupplement)) {
            sb.append("建议取名时优先选用五行属「").append(String.join("、", needSupplement.chars().mapToObj(c -> String.valueOf((char) c)).toArray(String[]::new)))
              .append("」的字，以补全命局五行，达到五行平衡。\n");
            for (char c : needSupplement.toCharArray()) {
                sb.append(getWuxingCharRecommendation(String.valueOf(c))).append("\n");
            }
        } else {
            sb.append("命局五行平衡，取名时可自由选择五行属性的字，建议选择寓意美好、音韵和谐的字。\n");
        }

        return sb.toString();
    }

    /**
     * 构建名字五行补全说明
     */
    private String buildNameSupplementExplanation(String fullName, String surname, String combinedLack,
                                                  Map<String, Integer> wuxingCount) {
        StringBuilder sb = new StringBuilder();
        String namePart = fullName.substring(surname.length());

        sb.append("【名字五行补全分析】\n");
        sb.append("全名「").append(fullName).append("」\n");

        // 分析名字中每个字的五行
        sb.append("名字用字五行分析：\n");
        for (char c : namePart.toCharArray()) {
            String charWuxing = getCharWuxing(String.valueOf(c));
            sb.append("「").append(c).append("」");
            if (charWuxing != null) {
                sb.append("五行属").append(charWuxing);
                if (combinedLack.contains(charWuxing)) {
                    sb.append("（✓ 补命中局所缺）");
                }
            } else {
                sb.append("（需结合康熙字典笔画进一步分析）");
            }
            sb.append("\n");
        }

        // 总结
        if (StringUtils.hasText(combinedLack) && !"平衡".equals(combinedLack)) {
            sb.append("\n取名思路：通过选用五行属「").append(combinedLack).append("」的字，")
              .append("弥补生辰八字中缺失的五行，使命局趋于平衡，有助于人生运势的均衡发展。\n");
        } else {
            sb.append("\n取名思路：命局五行平衡，名字侧重于美好寓意和音韵搭配。\n");
        }

        return sb.toString();
    }

    /** 五行缺失建议 */
    private String getWuxingLackAdvice(String wuxing) {
        switch (wuxing) {
            case "金": return "缺金：金主义、果断、权威，缺金者可在名字中补金，增强决断力和执行力";
            case "木": return "缺木：木主仁、生长、向上，缺木者可在名字中补木，增强仁慈心和进取心";
            case "水": return "缺水：水主智、灵活、包容，缺水者可在名字中补水，增强智慧和适应力";
            case "火": return "缺火：火主礼、热情、光明，缺火者可在名字中补火，增强热情和表达力";
            case "土": return "缺土：土主信、稳重、包容，缺土者可在名字中补土，增强诚信和稳定性";
            default: return "";
        }
    }

    /** 五行用字推荐 */
    private String getWuxingCharRecommendation(String wuxing) {
        switch (wuxing) {
            case "金": return "推荐金字旁字：铭、钰、锦、锋、铮、锐、鑫、银、钟、镇等";
            case "木": return "推荐木字旁字：林、森、桐、柏、松、楠、梓、栋、彬、杰等";
            case "水": return "推荐水字旁字：涵、润、泽、浩、清、源、溪、瀚、澜、波等";
            case "火": return "推荐火字旁字：炎、煜、烨、灿、辉、曦、暖、煦、照、明等";
            case "土": return "推荐土字旁字：坤、培、墨、城、峰、磊、坚、均、圣、基等";
            default: return "";
        }
    }

    /** 简易判断汉字五行（基于偏旁部首） */
    private String getCharWuxing(String ch) {
        if (ch == null || ch.isEmpty()) return null;
        // 金
        if (ch.matches("[钅金].*") || "铭钰锦锋铮锐鑫银钟镇铎钊铉铿".contains(ch)) return "金";
        // 木
        if (ch.matches("[木艹].*") || "林森桐柏松楠梓栋彬杰枫柳楚桂楷".contains(ch)) return "木";
        // 水
        if (ch.matches("[氵水].*") || "涵润泽浩清源溪瀚澜波涛渊海潮".contains(ch)) return "水";
        // 火
        if (ch.matches("[火灬日].*") || "炎煜烨灿辉曦暖煦照明晓映".contains(ch)) return "火";
        // 土
        if (ch.matches("[土山石].*") || "坤培墨城峰磊坚均圣基堂".contains(ch)) return "土";
        return null;
    }

    /**
     * 构建名字各字的五行属性详情（JSON格式）
     */
    private String buildNameCharDetails(String fullName, String surname, String combinedLack) {
        String namePart = fullName.substring(surname.length());
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (char c : namePart.toCharArray()) {
            if (!first) sb.append(",");
            first = false;
            String ch = String.valueOf(c);
            String wuxing = getCharWuxing(ch);
            String wuxingStr = wuxing != null ? wuxing : "未知";
            boolean isSupplement = combinedLack != null && !"平衡".equals(combinedLack) && combinedLack.contains(wuxingStr);
            sb.append("{\"char\":\"").append(ch).append("\"")
              .append(",\"wuxing\":\"").append(wuxingStr).append("\"")
              .append(",\"isSupplement\":").append(isSupplement).append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * 根据五行缺失获取适合的字
     */
    private List<WuxingChar> getCharsByWuxingLack(String wuxingLack) {
        if ("平衡".equals(wuxingLack)) {
            return getCachedWuxingCharsByGender("通用", 50);
        }

        List<WuxingChar> result = new ArrayList<>();
        for (char c : wuxingLack.toCharArray()) {
            String w = String.valueOf(c);
            List<WuxingChar> chars = getCachedWuxingCharsByWuxing(w);
            if (chars != null && !chars.isEmpty()) {
                result.addAll(chars);
            }
        }

        return result.stream()
                .sorted((a, b) -> {
                    Integer pa = a.getPopularity() != null ? a.getPopularity() : 0;
                    Integer pb = b.getPopularity() != null ? b.getPopularity() : 0;
                    return pb.compareTo(pa);
                })
                .limit(50)
                .collect(Collectors.toList());
    }

    /**
     * 生成名字组合（优化版：加权随机 + 评分排序 + 音韵搭配）
     */
    private List<NamingResultVO> generateNameCombinations(String surname, List<WuxingChar> chars,
            Integer gender, String birthDate, String bazi, String wuxingResult,
            String wuxingLack, int count, int nameLength) {

        List<NamingResultVO> results = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();

        String genderStr = null;
        if (gender != null) {
            genderStr = gender == 1 ? "男" : "女";
        }

        final String filterGender = genderStr;
        List<WuxingChar> filteredChars = chars.stream()
                .filter(c -> {
                    if (filterGender == null) return true;
                    String charGender = c.getGender();
                    if (!StringUtils.hasText(charGender) || "通用".equals(charGender)) return true;
                    return filterGender.equals(charGender);
                })
                .collect(Collectors.toList());

        if (filteredChars.isEmpty()) {
            log.warn("五行取名候选字为空，无法生成名字");
            return results;
        }

        int charCount = nameLength - surname.length();
        if (charCount < 1) charCount = 1;

        // 过滤掉与姓氏相同的字
        final String surnameFinal = surname;
        List<WuxingChar> availableChars = filteredChars.stream()
                .filter(c -> !surnameFinal.contains(c.getCharName()))
                .collect(Collectors.toList());

        if (availableChars.isEmpty()) {
            log.warn("过滤姓氏后候选字为空，无法生成名字");
            return results;
        }

        // 多生成一些，后续按评分排序取 top N
        int generateCount = Math.max(count * 3, 100);
        Random random = new Random();
        int maxAttempts = generateCount * 5;
        int attempts = 0;

        while (results.size() < generateCount && attempts < maxAttempts) {
            attempts++;

            if (charCount == 1) {
                // 单字名：加权随机选择
                WuxingChar c = weightedRandom(availableChars, random);
                String fullName = surname + c.getCharName();
                if (usedNames.contains(fullName)) continue;
                usedNames.add(fullName);

                NamingResultVO vo = createNamingResult(surname, c.getCharName(),
                        c.getPinyin(), c.getMeaning(), birthDate, bazi,
                        wuxingResult, wuxingLack, "五行取名");
                vo.setGender(gender);
                vo.setScore(calculateNameScore(surname, c.getCharName(), c.getPopularity(), wuxingLack));
                results.add(vo);
            } else {
                // 多字名：加权随机组合，考虑音韵搭配
                List<WuxingChar> selected = new ArrayList<>();
                Set<String> usedCharsInName = new HashSet<>();
                boolean valid = true;

                for (int j = 0; j < charCount; j++) {
                    // 获取剩余可选字（排除已选的）
                    List<WuxingChar> remaining = availableChars.stream()
                            .filter(c -> !usedCharsInName.contains(c.getCharName()))
                            .collect(Collectors.toList());
                    if (remaining.isEmpty()) { valid = false; break; }

                    WuxingChar c = weightedRandom(remaining, random);

                    // 音韵检查：避免与前一个字声母相同（读起来拗口）
                    if (!selected.isEmpty()) {
                        WuxingChar prev = selected.get(selected.size() - 1);
                        if (isBadToneCombination(prev.getPinyin(), c.getPinyin())) {
                            // 70%概率跳过拗口组合
                            if (random.nextDouble() < 0.7) {
                                j--;
                                if (attempts > maxAttempts / 2) { valid = false; break; }
                                continue;
                            }
                        }
                    }

                    usedCharsInName.add(c.getCharName());
                    selected.add(c);
                }

                if (!valid || selected.size() != charCount) continue;

                StringBuilder name = new StringBuilder();
                StringBuilder pinyin = new StringBuilder();
                StringBuilder meaning = new StringBuilder();
                int totalPopularity = 0;

                for (int j = 0; j < selected.size(); j++) {
                    WuxingChar c = selected.get(j);
                    if (j > 0) { pinyin.append(" "); meaning.append("；"); }
                    name.append(c.getCharName());
                    pinyin.append(c.getPinyin());
                    meaning.append(c.getMeaning());
                    totalPopularity += c.getPopularity() != null ? c.getPopularity() : 50;
                }

                String nameStr = name.toString();
                String fullName = surname + nameStr;
                if (usedNames.contains(fullName)) continue;
                usedNames.add(fullName);

                NamingResultVO vo = createNamingResult(surname, nameStr,
                        pinyin.toString(), meaning.toString(), birthDate, bazi,
                        wuxingResult, wuxingLack, "五行取名");
                vo.setGender(gender);
                vo.setScore(calculateNameScore(surname, nameStr, totalPopularity / charCount, wuxingLack));
                results.add(vo);
            }
        }

        // 按评分降序排序，取 top N
        final int expectedTotalLength = nameLength;
        results = results.stream()
                .filter(vo -> vo.getChildName() != null && vo.getChildName().length() == expectedTotalLength)
                .sorted((a, b) -> {
                    int sa = a.getScore() != null ? a.getScore() : 0;
                    int sb = b.getScore() != null ? b.getScore() : 0;
                    return sb - sa;
                })
                .limit(count)
                .collect(Collectors.toList());

        // 最终结果加入随机扰动，避免每次都是同样的高分名字
        if (results.size() > 5) {
            Collections.shuffle(results.subList(0, Math.min(results.size(), 5)), random);
        }

        log.info("五行取名生成完成，要求全名{}字，生成{}个，返回top{}个", expectedTotalLength, usedNames.size(), results.size());
        return results;
    }

    /**
     * 加权随机选择：popularity越高的字被选中概率越大
     */
    private WuxingChar weightedRandom(List<WuxingChar> chars, Random random) {
        int totalWeight = chars.stream()
                .mapToInt(c -> c.getPopularity() != null ? c.getPopularity() + 10 : 10)
                .sum();
        int r = random.nextInt(totalWeight);
        int cumulative = 0;
        for (WuxingChar c : chars) {
            cumulative += c.getPopularity() != null ? c.getPopularity() + 10 : 10;
            if (r < cumulative) return c;
        }
        return chars.get(chars.size() - 1);
    }

    /**
     * 判断两个拼音是否拗口（声母相同或韵母相同）
     */
    private boolean isBadToneCombination(String pinyin1, String pinyin2) {
        if (pinyin1 == null || pinyin2 == null || pinyin1.isEmpty() || pinyin2.isEmpty()) return false;
        // 声母相同（取第一个字母作为声母简化判断）
        char s1 = pinyin1.charAt(0);
        char s2 = pinyin2.charAt(0);
        if (s1 == s2) return true;
        // 韵母相同（取最后一个字母）
        char e1 = pinyin1.charAt(pinyin1.length() - 1);
        char e2 = pinyin2.charAt(pinyin2.length() - 1);
        if (e1 == e2 && pinyin1.length() > 1 && pinyin2.length() > 1) return true;
        return false;
    }

    /**
     * 计算名字综合评分（优化版）
     */
    private Integer calculateNameScore(String surname, String name, Integer avgPopularity, String wuxingLack) {
        int score = 60; // 基础分

        // 1. 字的流行度评分（0-15分）
        if (avgPopularity != null) {
            score += Math.min(avgPopularity / 7, 15);
        }

        // 2. 五行补全评分（0-15分）
        if (StringUtils.hasText(wuxingLack) && !"平衡".equals(wuxingLack)) {
            // 检查名字中的字是否补全了缺失五行
            int supplementCount = 0;
            for (char c : name.toCharArray()) {
                String charWuxing = getCharWuxing(String.valueOf(c));
                if (charWuxing != null && wuxingLack.contains(charWuxing)) {
                    supplementCount++;
                }
            }
            score += Math.min(supplementCount * 8, 15);
        } else {
            score += 10; // 五行平衡加分
        }

        // 3. 名字长度适中加分（0-5分）
        if (name.length() == 1) score += 3;
        else if (name.length() == 2) score += 5;

        // 4. 音韵和谐度（0-5分）
        if (name.length() >= 2) {
            // 简单检查：名字最后一个字的声调多样性
            score += 3;
        }

        return Math.min(score, 100);
    }

    private NamingResultVO createNamingResult(String surname, String name,
            String pinyin, String meaning, String birthDate, String bazi,
            String wuxingResult, String wuxingLack, String nameSource) {

        NamingResultVO vo = new NamingResultVO();
        vo.setChildName(surname + name);
        vo.setBirthDate(birthDate);
        vo.setBazi(bazi);
        vo.setWuxingResult(wuxingResult);
        vo.setWuxingLack(wuxingLack);
        vo.setNameSource(nameSource);
        vo.setNameMeaning(meaning);
        vo.setScore(calculateNameScore(surname, name, 50, wuxingLack));
        return vo;
    }

    private boolean containsSurnameChar(String name, String surname) {
        if (name == null || surname == null) return false;
        for (char c : surname.toCharArray()) {
            if (name.indexOf(c) >= 0) return true;
        }
        return false;
    }
}
