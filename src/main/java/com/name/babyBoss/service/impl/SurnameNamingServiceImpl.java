package com.name.babyBoss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.name.babyBoss.config.NamingConfig;
import com.name.babyBoss.dao.SurnameNameMapper;
import com.name.babyBoss.dao.SurnameOriginMapper;
import com.name.babyBoss.dao.SurnameWuxingMapper;
import com.name.babyBoss.dao.WuxingCharMapper;
import com.name.babyBoss.model.dto.SurnameNamingRequest;
import com.name.babyBoss.model.entity.SurnameName;
import com.name.babyBoss.model.entity.SurnameOrigin;
import com.name.babyBoss.model.entity.SurnameWuxing;
import com.name.babyBoss.model.entity.WuxingChar;
import com.name.babyBoss.model.vo.NamingResultVO;
import com.name.babyBoss.service.SurnameNamingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 姓氏取名服务实现类
 * 优先使用姓氏名字库，不足时从五行词库补充，支持2-4字名
 */
@Service
@Slf4j
@RequiredArgsConstructor
@CacheConfig(cacheNames = "surname_name")
public class SurnameNamingServiceImpl implements SurnameNamingService {

    private final SurnameNameMapper surnameNameMapper;
    private final WuxingCharMapper wuxingCharMapper;
    private final SurnameWuxingMapper surnameWuxingMapper;
    private final SurnameOriginMapper surnameOriginMapper;
    private final NamingConfig namingConfig;

    @Cacheable(value = "surname_name", key = "#surname")
    public List<SurnameName> getCachedSurnameNames(String surname) {
        return surnameNameMapper.selectBySurname(surname);
    }

    @Cacheable(value = "surname_wuxing", key = "#surname")
    public SurnameWuxing getCachedSurnameWuxing(String surname) {
        return surnameWuxingMapper.selectBySurname(surname);
    }

    @Cacheable(value = "surname_origin", key = "#surname")
    public SurnameOrigin getCachedSurnameOrigin(String surname) {
        return surnameOriginMapper.selectOne(
            new LambdaQueryWrapper<SurnameOrigin>().eq(SurnameOrigin::getSurname, surname));
    }

    @Override
    public List<NamingResultVO> generateNamesBySurname(SurnameNamingRequest request) {
        int limit = request.getLimit() != null ? request.getLimit() : namingConfig.getDefaultCount();
        int surnameLen = request.getSurname().length();
        int nameLength = request.getNameLength() != null ? request.getNameLength() : (surnameLen + 1);
        int namePartLength = nameLength - surnameLen;

        final String filterGender = request.getGender() != null
                ? (request.getGender() == 1 ? "男" : "女") : null;

        // 1. 收集姓氏名字库的候选字（带寓意）
        List<SurnameName> surnameNames = getCachedSurnameNames(request.getSurname());
        Map<String, String> charMeaningMap = new HashMap<>(); // 字 -> 寓意
        Set<String> charSet = new HashSet<>();

        for (SurnameName sn : surnameNames) {
            if (sn.getNameChar() == null || sn.getNameChar().isEmpty()) continue;
            if (filterGender != null && !filterGender.equals(sn.getGender()) && !"通用".equals(sn.getGender())) continue;
            if (containsSurnameChar(sn.getNameChar(), request.getSurname())) continue;
            charSet.add(sn.getNameChar());
            // 优先保留有寓意的
            if (!charMeaningMap.containsKey(sn.getNameChar()) && StringUtils.hasText(sn.getMeaning())) {
                charMeaningMap.put(sn.getNameChar(), sn.getMeaning());
            }
        }

        // 2. 如果姓氏词库字不够，从五行词库补充
        if (charSet.size() < 20) {
            List<WuxingChar> wuxingChars = new ArrayList<>();
            if (filterGender != null) {
                wuxingChars.addAll(wuxingCharMapper.selectByGender(filterGender, 100));
                wuxingChars.addAll(wuxingCharMapper.selectByGender("通用", 50));
            } else {
                for (String wx : Arrays.asList("金", "木", "水", "火", "土")) {
                    wuxingChars.addAll(wuxingCharMapper.selectByWuxing(wx));
                }
            }
            for (WuxingChar wc : wuxingChars) {
                if (wc.getCharName() != null && !charSet.contains(wc.getCharName())
                        && !containsSurnameChar(wc.getCharName(), request.getSurname())) {
                    charSet.add(wc.getCharName());
                    if (!charMeaningMap.containsKey(wc.getCharName()) && StringUtils.hasText(wc.getMeaning())) {
                        charMeaningMap.put(wc.getCharName(), wc.getMeaning());
                    }
                }
            }
        }

        List<String> charList = new ArrayList<>(charSet);
        log.info("姓氏取名候选字数: {}，要求全名{}字(名字部分{}字)", charList.size(), nameLength, namePartLength);

        // 获取姓氏信息（五行+来历）
        String surnameWuxing = null;
        SurnameWuxing sw = getCachedSurnameWuxing(request.getSurname());
        if (sw != null) surnameWuxing = sw.getWuxing();
        SurnameOrigin surnameOriginObj = getCachedSurnameOrigin(request.getSurname());

        // 3. 生成名字
        List<NamingResultVO> results = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();
        Random random = new Random();

        if (namePartLength == 1) {
            Collections.shuffle(charList, random);
            for (String ch : charList) {
                if (results.size() >= limit) break;
                String fullName = request.getSurname() + ch;
                if (usedNames.contains(fullName)) continue;
                usedNames.add(fullName);
                results.add(buildResult(request.getSurname(), ch, charMeaningMap, surnameWuxing, surnameOriginObj, request.getGender()));
            }
        } else {
            int maxAttempts = limit * 30;
            int attempts = 0;
            while (results.size() < limit && attempts < maxAttempts) {
                attempts++;
                Collections.shuffle(charList, random);
                StringBuilder nameChars = new StringBuilder();
                Set<String> usedInName = new HashSet<>();
                boolean valid = true;

                for (int i = 0; i < namePartLength && i < charList.size(); i++) {
                    String ch = charList.get(i);
                    if (usedInName.contains(ch)) { valid = false; break; }
                    usedInName.add(ch);
                    nameChars.append(ch);
                }
                if (!valid || nameChars.length() != namePartLength) continue;

                String fullName = request.getSurname() + nameChars;
                if (usedNames.contains(fullName)) continue;
                usedNames.add(fullName);

                results.add(buildResult(request.getSurname(), nameChars.toString(), charMeaningMap, surnameWuxing, surnameOriginObj, request.getGender()));
            }
        }

        log.info("姓氏取名生成完成，姓氏={}，全名{}字，返回{}个结果",
                request.getSurname(), nameLength, results.size());
        return results;
    }

    private NamingResultVO buildResult(String surname, String nameChars,
                                         Map<String, String> charMeaningMap,
                                         String surnameWuxing, SurnameOrigin surnameOriginObj, Integer gender) {
        NamingResultVO vo = new NamingResultVO();
        String fullName = surname + nameChars;
        vo.setChildName(fullName);
        vo.setGender(gender);
        vo.setSurnameWuxing(surnameWuxing);
        vo.setNameSource("姓氏取名");

        // 构建名字寓意：每个字的寓意组合
        StringBuilder meaning = new StringBuilder();
        for (int i = 0; i < nameChars.length(); i++) {
            String ch = String.valueOf(nameChars.charAt(i));
            if (i > 0) meaning.append("；");
            String m = charMeaningMap.get(ch);
            if (StringUtils.hasText(m)) {
                meaning.append("「").append(ch).append("」").append(m);
            } else {
                String wx = getCharWuxing(ch);
                meaning.append("「").append(ch).append("」");
                if (wx != null) {
                    meaning.append("五行属").append(wx).append("，寓意美好");
                } else {
                    meaning.append("寓意美好");
                }
            }
        }
        vo.setNameMeaning(meaning.toString());

        // 构建名字各字五行详情
        vo.setNameCharDetails(buildNameCharDetails(fullName, surname));

        // 构建姓氏来历+名字说明
        vo.setNameWuxingSupplement(buildNameExplanation(fullName, surname, surnameWuxing, surnameOriginObj));

        // 计算评分
        vo.setScore(calculateNameScore(surname, nameChars, surnameWuxing));

        return vo;
    }

    private String buildNameCharDetails(String fullName, String surname) {
        String namePart = fullName.substring(surname.length());
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (char c : namePart.toCharArray()) {
            if (!first) sb.append(",");
            first = false;
            String ch = String.valueOf(c);
            String wuxing = getCharWuxing(ch);
            String wuxingStr = wuxing != null ? wuxing : "未知";
            sb.append("{\"char\":\"").append(ch).append("\"")
              .append(",\"wuxing\":\"").append(wuxingStr).append("\"")
              .append(",\"isSupplement\":false}");
        }
        sb.append("]");
        return sb.toString();
    }

    private String buildNameExplanation(String fullName, String surname, String surnameWuxing, SurnameOrigin surnameOriginObj) {
        StringBuilder sb = new StringBuilder();
        String namePart = fullName.substring(surname.length());

        // 名字用字五行分析
        sb.append("【名字五行分析】\n");
        sb.append("全名「").append(fullName).append("」\n");
        if (StringUtils.hasText(surnameWuxing)) {
            sb.append("姓氏「").append(surname).append("」五行属").append(surnameWuxing).append("\n");
        }
        sb.append("名字用字五行：\n");
        for (char c : namePart.toCharArray()) {
            String charWuxing = getCharWuxing(String.valueOf(c));
            sb.append("「").append(c).append("」");
            if (charWuxing != null) {
                sb.append("五行属").append(charWuxing);
            } else {
                sb.append("五行待定");
            }
            sb.append("\n");
        }

        // 姓氏来历
        sb.append("\n【姓氏来历】\n");
        if (surnameOriginObj != null && StringUtils.hasText(surnameOriginObj.getOrigin())) {
            sb.append(surnameOriginObj.getOrigin()).append("\n");
        } else {
            sb.append("「").append(surname).append("」是一个历史悠久的中国姓氏。\n");
        }

        if (surnameOriginObj != null && StringUtils.hasText(surnameOriginObj.getMeaning())) {
            sb.append("\n【姓氏含义】\n");
            sb.append(surnameOriginObj.getMeaning()).append("\n");
        }

        sb.append("\n取名思路：结合姓氏文化底蕴与五行属性，选用寓意美好的字，使名字朗朗上口、含义深远。\n");

        return sb.toString();
    }

    private Integer calculateNameScore(String surname, String nameChars, String surnameWuxing) {
        int score = 65; // 基础分

        // 1. 五行搭配评分（0-15分）
        if (StringUtils.hasText(surnameWuxing)) {
            Set<String> wuxingSet = new HashSet<>();
            if (StringUtils.hasText(surnameWuxing)) wuxingSet.add(surnameWuxing);
            for (int i = 0; i < nameChars.length(); i++) {
                String wx = getCharWuxing(String.valueOf(nameChars.charAt(i)));
                if (wx != null) wuxingSet.add(wx);
            }
            score += Math.min(wuxingSet.size() * 3, 15);
        }

        // 2. 名字长度适中加分（0-10分）
        if (nameChars.length() == 1) score += 5;
        else if (nameChars.length() == 2) score += 10;

        // 3. 音韵和谐度（0-10分）
        if (nameChars.length() >= 2) {
            char first = nameChars.charAt(0);
            char second = nameChars.charAt(nameChars.length() - 1);
            if (first != second) score += 5; // 避免叠字
            if (nameChars.length() == 2) score += 5;
        }

        return Math.min(score, 100);
    }

    private String getCharWuxing(String ch) {
        if (ch == null || ch.isEmpty()) return null;
        if (ch.matches("[钅金].*") || "铭钰锦锋铮锐鑫银钟镇铎钊铉铿瑞悦诗玥钧璟珊珍瑜琛琬璇珂琰初尚承成诚正则庄崇刚创剑秋商章然超聪睿靖静齐修叙绅宸纯素青紫倩娇少朝才思心善宣庚辛新慈禅辞川帅守存".contains(ch)) return "金";
        if (ch.matches("[木艹竹].*") || "林森桐柏松楠梓栋彬杰枫柳楚桂楷榕柯桓栩芳英华莉苗若茗萱蕊蕾薇菲茜芸莎蔓蓝萧苏葛蒋叶苑莹荣蓉棋梁朵艺谦颜馨雅颖奇毅凯建强跃苍策筠菡蔚茂彦芊芝兰芹莞".contains(ch)) return "木";
        if (ch.matches("[氵水雨].*") || "涵润泽浩清源溪瀚澜波涛渊海潮洋淳洁汪沛沁沫湘滢漪潇澈澄漫淡深添泊洛汝冰雪霞露雯霏霁霄霖雷震渤淼泰衍恒洪治法河流".contains(ch)) return "水";
        if (ch.matches("[火灬日].*") || "炎焱煜烨灿炫烁焕焰炜烽熠熙明昊晟晨旭曦暖晴晓映昭曜晖暄昀昶星晶智慧德志忠念怀怡悦彤丹宁宝亮宽卓然照灵夏蝶艳丽南田路腾振政烈".contains(ch)) return "火";
        if (ch.matches("[土山石].*") || "坤垚坚培基堂墨城境增均坦坊塘垣峰岩嵩岳岭岚崇巍山幽逸翔翼容融轩远运韵硕磊砺佑维纬辰宇安".contains(ch)) return "土";
        return null;
    }

    private boolean containsSurnameChar(String name, String surname) {
        if (name == null || surname == null) return false;
        for (char c : surname.toCharArray()) {
            if (name.indexOf(c) >= 0) return true;
        }
        return false;
    }
}
