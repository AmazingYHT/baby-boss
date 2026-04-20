package com.name.babyBoss.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.name.babyBoss.config.NamingConfig;
import com.name.babyBoss.config.OpenAiConfig;
import com.name.babyBoss.dao.SurnameWuxingMapper;
import com.name.babyBoss.model.dto.AiNamingRequest;
import com.name.babyBoss.model.entity.SurnameWuxing;
import com.name.babyBoss.model.vo.NamingResultVO;
import com.name.babyBoss.service.AiNamingService;
import com.name.babyBoss.service.WuxingNamingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * AI取名服务实现类
 * 调用OpenAI API生成智能取名建议
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiNamingServiceImpl implements AiNamingService {
    
    private final OpenAiConfig openAiConfig;
    private final WuxingNamingService wuxingNamingService;
    private final SurnameWuxingMapper surnameWuxingMapper;
    private final NamingConfig namingConfig;

    private volatile OkHttpClient client;

    @Cacheable(value = "surname_wuxing", key = "#surname")
    public SurnameWuxing getCachedSurnameWuxing(String surname) {
        return surnameWuxingMapper.selectBySurname(surname);
    }

    /**
     * 获取OkHttpClient实例（线程安全的双重检查锁）
     */
    private OkHttpClient getHttpClient() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    client = new OkHttpClient.Builder()
                            .connectTimeout(openAiConfig.getTimeout() != null ? openAiConfig.getTimeout() : 30000, TimeUnit.MILLISECONDS)
                            .readTimeout(60, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .build();
                }
            }
        }
        return client;
    }

    /**
     * 使用AI生成名字
     * 
     * @param request AI取名请求参数
     * @return 取名结果列表
     */
    @Override
    public List<NamingResultVO> generateNamesByAi(AiNamingRequest request) {
        if (request == null || !StringUtils.hasText(request.getSurname())) {
            throw new IllegalArgumentException("姓氏不能为空");
        }
        
        LocalDateTime birthDateTime = request.getBirthDateTime();
        if (birthDateTime == null) {
            birthDateTime = LocalDateTime.now();
        }
        
        String birthDateStr = birthDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Integer birthHour = birthDateTime.getHour();
        
        // 计算八字和五行
        String bazi = wuxingNamingService.calculateBazi(birthDateStr, birthHour);
        String[] gzParts = splitBazi(bazi);
        String wuxingResult = wuxingNamingService.analyzeWuxing(gzParts[0], gzParts[1], gzParts[2], gzParts[3]);
        String wuxingLack = extractWuxingLack(wuxingResult);
        
        // 构建AI请求提示词
        String prompt = buildPrompt(request, bazi, wuxingResult, wuxingLack);
        
        // 调用OpenAI API
        String aiResponse = callOpenAi(prompt);
        
        // 解析AI响应并生成取名结果
        int count = request.getCount() != null ? request.getCount() : namingConfig.getAiDefaultCount();
        int nameLength = request.getNameLength() != null ? request.getNameLength() : 3;
        int namePartLength = nameLength - request.getSurname().length();
        if (namePartLength < 1) namePartLength = 1;
        return parseAiResponse(aiResponse, request.getSurname(), request.getGender(),
                birthDateStr, bazi, wuxingResult, wuxingLack, count, namePartLength);
    }

    /**
     * 构建AI请求提示词
     */
    private String buildPrompt(AiNamingRequest request, String bazi, String wuxingResult, String wuxingLack) {
        StringBuilder sb = new StringBuilder();
        sb.append("请为姓\"").append(request.getSurname()).append("\"的宝宝起名。\n");
        
        LocalDateTime birthDateTime = request.getBirthDateTime();
        sb.append("出生日期：").append(birthDateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        sb.append(" ").append(birthDateTime.getHour()).append("时。\n");
        sb.append("八字：").append(formatBazi(bazi)).append("\n");
        sb.append("五行分析：").append(wuxingResult).append("\n");
        sb.append("五行缺失：").append(wuxingLack).append("\n");
        
        // 性别：1-男，2-女
        if (request.getGender() != null) {
            sb.append("性别：").append(request.getGender() == 1 ? "男" : "女").append("\n");
        }
        
        if (StringUtils.hasText(request.getWuxingPrefer())) {
            sb.append("五行偏好：").append(request.getWuxingPrefer()).append("\n");
        }
        
        int nameLength = request.getNameLength() != null ? request.getNameLength() : 3;
        int namePartLength = nameLength - request.getSurname().length();
        if (namePartLength < 1) namePartLength = 1;
        sb.append("【重要】名字字数要求：全名共").append(nameLength).append("个字。\n");
        sb.append("姓氏\"").append(request.getSurname()).append("\"占").append(request.getSurname().length()).append("个字，名字部分需要").append(namePartLength).append("个字。\n");
        sb.append("例如：姓\"").append(request.getSurname()).append("\"，全名").append(nameLength).append("个字，则名字部分为").append(namePartLength).append("个字。\n");
        sb.append("\n请根据以上信息生成").append(request.getCount() != null ? request.getCount() : namingConfig.getAiDefaultCount()).append("个名字建议。");
        sb.append("每个名字必须严格符合以下要求：\n");
        sb.append("1. 【禁止】名字部分绝对不能包含姓氏\"").append(request.getSurname()).append("\"中的任何字符，避免出现叠词。\n");
        sb.append("2. 【禁止】名字部分不能与姓氏相同或相似。\n");
        sb.append("3. 补充五行缺失，寓意美好\n");
        sb.append("4. 字音和谐，朗朗上口\n");
        sb.append("5. 避免生僻字、谐音不好的字\n");
        sb.append("6. 符合传统取名文化\n\n");
        sb.append("请以JSON数组格式返回，格式如下：\n");
        sb.append("[{\"name\":\"名字部分\",\"pinyin\":\"拼音\",\"meaning\":\"寓意解释\",\"source\":\"出处或典故\"}]\n");
        sb.append("【关键提醒】name字段只包含名字部分（不含姓氏），必须恰好").append(namePartLength).append("个字，且不能包含姓氏字符\"").append(request.getSurname()).append("\"。\n");
        sb.append("请直接返回JSON数组，不要包含其他文字说明。");
        
        return sb.toString();
    }

    /**
     * 格式化八字显示
     */
    private String formatBazi(String bazi) {
        if (!StringUtils.hasText(bazi) || bazi.length() < 8) {
            return bazi;
        }
        
        return bazi.substring(0, 2) + "年 " + 
               bazi.substring(2, 4) + "月 " + 
               bazi.substring(4, 6) + "日 " + 
               bazi.substring(6, 8) + "时";
    }

    /**
     * 分割八字字符串
     */
    private String[] splitBazi(String bazi) {
        if (!StringUtils.hasText(bazi) || bazi.length() < 8) {
            return new String[]{"", "", "", ""};
        }
        
        return new String[]{
            bazi.substring(0, 2),  // 干支年
            bazi.substring(2, 4),  // 干支月
            bazi.substring(4, 6),  // 干支日
            bazi.substring(6, 8)   // 干支时
        };
    }

    /**
     * 从五行结果中提取缺失的五行
     */
    private String extractWuxingLack(String wuxingResult) {
        if (!StringUtils.hasText(wuxingResult)) {
            return "平衡";
        }
        
        String wuxingStr = wuxingResult;
        if (wuxingResult.contains("您的八字五行为：")) {
            int idx = wuxingResult.indexOf("您的八字五行为：") + "您的八字五行为：".length();
            wuxingStr = wuxingResult.substring(idx);
            if (wuxingStr.contains("\n")) {
                wuxingStr = wuxingStr.substring(0, wuxingStr.indexOf("\n"));
            }
        }
        
        String[] wuxings = {"金", "木", "水", "火", "土"};
        StringBuilder lack = new StringBuilder();
        for (String w : wuxings) {
            if (!wuxingStr.contains(w)) {
                lack.append(w);
            }
        }
        
        return lack.length() == 0 ? "平衡" : lack.toString();
    }

    /**
     * 调用OpenAI API
     */
    private String callOpenAi(String prompt) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", openAiConfig.getModel() != null ? openAiConfig.getModel() : "gpt-3.5-turbo");
            
            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);
            messages.add(message);
            requestBody.put("messages", messages);
            
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);
            
            String apiUrl = openAiConfig.getBaseUrl();
            if (!apiUrl.endsWith("/chat/completions")) {
                apiUrl = apiUrl + "/chat/completions";
            }
            
            log.info("调用AI API: {}", apiUrl);
            log.info("请求模型: {}", openAiConfig.getModel());
            log.debug("请求内容: {}", requestBody.toJSONString());
            
            Request request = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + openAiConfig.getApiKey())
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody.toJSONString(), MediaType.parse("application/json")))
                    .build();

            OkHttpClient httpClient = getHttpClient();
            Response response = httpClient.newCall(request).execute();
            
            String responseBody = response.body() != null ? response.body().string() : "";
            log.info("API响应状态码: {}", response.code());
            log.info("API响应内容: {}", responseBody);
            
            if (response.isSuccessful() && StringUtils.hasText(responseBody)) {
                JSONObject result = JSON.parseObject(responseBody);
                JSONArray choices = result.getJSONArray("choices");
                log.info("choices数组: {}", choices);
                if (choices != null && choices.size() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    JSONObject messageObj = choice.getJSONObject("message");
                    log.info("message对象: {}", messageObj);
                    if (messageObj != null) {
                        String content = messageObj.getString("content");
                        log.info("提取的content长度: {}", content != null ? content.length() : 0);
                        return content;
                    } else {
                        log.error("message对象为空");
                    }
                } else {
                    log.error("choices数组为空或不存在");
                }
            } else {
                log.error("OpenAI API调用失败: HTTP {}", response.code());
                log.error("错误响应详情: {}", responseBody);
            }
        } catch (Exception e) {
            log.error("调用OpenAI API异常", e);
        }
        
        return "";
    }

    /**
     * 解析AI响应并生成取名结果
     */
    private List<NamingResultVO> parseAiResponse(String aiResponse, String surname, 
            Integer gender, String birthDate, String bazi, String wuxingResult, 
            String wuxingLack, int count, int namePartLength) {
        
        List<NamingResultVO> results = new ArrayList<>();
        
        log.info("开始解析AI响应，响应长度: {}", aiResponse != null ? aiResponse.length() : 0);
        
        if (!StringUtils.hasText(aiResponse)) {
            log.warn("AI响应为空，无法生成名字");
            return results;
        }
        
        try {
            // 清理响应内容（去掉可能的markdown标记）
            String cleanedResponse = aiResponse
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();
            
            log.info("清理后的响应: {}", cleanedResponse.substring(0, Math.min(200, cleanedResponse.length())));
            
            JSONArray array = JSON.parseArray(cleanedResponse);
            log.info("解析后的数组大小: {}", array != null ? array.size() : 0);
            
            if (array == null || array.isEmpty()) {
                // 如果不是数组格式，尝试解析为对象
                JSONObject obj = JSON.parseObject(cleanedResponse);
                if (obj != null && obj.containsKey("names")) {
                    array = obj.getJSONArray("names");
                }
            }
            
            if (array != null) {
                for (int i = 0; i < array.size() && results.size() < count; i++) {
                    JSONObject item = array.getJSONObject(i);
                    
                    String name = item.getString("name");
                    if (name == null || name.isEmpty()) continue;
                    
                    // 强校验：名字部分字数必须严格匹配
                    if (name.length() != namePartLength) {
                        log.warn("AI返回名字\"{}\"字数为{}，要求{}，已跳过", name, name.length(), namePartLength);
                        continue;
                    }
                    
                    // 强校验：名字部分不能包含姓氏字符（避免叠词）
                    if (containsSurnameChar(name, surname)) {
                        log.warn("AI返回名字\"{}\"包含姓氏\"{}\"字符，已跳过", name, surname);
                        continue;
                    }
                    
                    NamingResultVO vo = new NamingResultVO();
                    vo.setChildName(surname + name);
                    vo.setGender(gender);
                    vo.setBirthDate(birthDate);
                    vo.setBazi(bazi);
                    vo.setWuxingResult(wuxingResult);
                    vo.setWuxingLack(wuxingLack);
                    vo.setNameSource("AI取名 - " + (item.getString("source") != null ? item.getString("source") : "智能推荐"));
                    vo.setNameMeaning(item.getString("meaning") != null ? item.getString("meaning") : "");
                    vo.setScore(calculateAiScore(name, wuxingLack));

                    // 构建名字各字五行详情
                    StringBuilder charDetails = new StringBuilder("[");
                    String nameStr = name;
                    boolean firstChar = true;
                    for (int ci = 0; ci < nameStr.length(); ci++) {
                        String ch = String.valueOf(nameStr.charAt(ci));
                        String charWuxing = getCharWuxingFromResult(ch, wuxingResult);
                        if (!firstChar) charDetails.append(",");
                        firstChar = false;
                        charDetails.append("{\"char\":\"").append(ch).append("\"")
                                  .append(",\"wuxing\":\"").append(charWuxing != null ? charWuxing : "未知").append("\"")
                                  .append(",\"isSupplement\":false}");
                    }
                    charDetails.append("]");
                    vo.setNameCharDetails(charDetails.toString());

                    // 构建五行分析说明
                    StringBuilder supplement = new StringBuilder();
                    supplement.append("【名字五行分析】\n");
                    supplement.append("全名「").append(surname).append(name).append("」\n");
                    if (wuxingResult != null) {
                        supplement.append("八字五行：").append(wuxingResult).append("\n");
                    }
                    if (wuxingLack != null && !"平衡".equals(wuxingLack)) {
                        supplement.append("五行缺：").append(wuxingLack).append("\n");
                    } else {
                        supplement.append("五行平衡\n");
                    }
                    supplement.append("名字用字五行分析：\n");
                    for (int ci = 0; ci < nameStr.length(); ci++) {
                        String ch = String.valueOf(nameStr.charAt(ci));
                        String charWuxing = getCharWuxingFromResult(ch, wuxingResult);
                        supplement.append("「").append(ch).append("」");
                        if (charWuxing != null) {
                            supplement.append("五行属").append(charWuxing);
                        } else {
                            supplement.append("五行待定");
                        }
                        supplement.append("\n");
                    }
                    supplement.append("\nAI取名思路：结合八字五行与用户期望，智能推荐寓意美好、音韵和谐的名字。\n");
                    vo.setNameWuxingSupplement(supplement.toString());

                    // 姓氏五行
                    vo.setSurnameWuxing(getSurnameWuxing(surname));

                    results.add(vo);
                }
                log.info("成功生成{}个名字", results.size());
            }
        } catch (Exception e) {
            log.error("解析AI响应失败: {}", aiResponse, e);
        }
        
        return results;
    }

    /**
     * 计算AI名字评分
     */
    private Integer calculateAiScore(String name, String wuxingLack) {
        int baseScore = 75;
        
        // AI生成的名字基础评分较高
        if (!StringUtils.hasText(wuxingLack) || "平衡".equals(wuxingLack)) {
            baseScore += 15;
        } else {
            baseScore += 10;
        }
        
        // 名字长度评分
        if (name != null && name.length() >= 2) {
            baseScore += 5;
        }
        
        return Math.min(baseScore, 100);
    }

    private String getCharWuxingFromResult(String ch, String wuxingResult) {
        if (ch == null || ch.isEmpty()) return null;
        // 根据偏旁部首判断五行
        if (ch.matches("[钅金].*") || "铭钰锦锋铮锐鑫银钟镇铎钊铉铿瑞悦诗玥钧璟珊珍瑜琛琬璇珂琰初尚承成诚正则庄崇刚创剑秋商章然超聪睿靖静齐修叙绅宸纯素青紫倩娇少朝才思心善宣庚辛新慈禅辞川帅守存".contains(ch)) return "金";
        if (ch.matches("[木艹竹].*") || "林森桐柏松楠梓栋彬杰枫柳楚桂楷榕柯桓栩芳英华莉苗若茗萱蕊蕾薇菲茜芸莎蔓蓝萧苏葛蒋叶苑莹荣蓉棋梁朵艺谦颜馨雅颖奇毅凯建强跃苍策筠菡蔚茂彦芊芝兰芹莞".contains(ch)) return "木";
        if (ch.matches("[氵水雨].*") || "涵润泽浩清源溪瀚澜波涛渊海潮洋淳洁汪沛沁沫湘滢漪潇澈澄漫淡深添泊洛汝冰雪霞露雯霏霁霄霖雷震渤淼泰衍恒洪治法河流".contains(ch)) return "水";
        if (ch.matches("[火灬日].*") || "炎焱煜烨灿炫烁焕焰炜烽熠熙明昊晟晨旭曦暖晴晓映昭曜晖暄昀昶星晶智慧德志忠念怀怡悦彤丹宁宝亮宽卓然照灵夏蝶艳丽南田路腾振政烈".contains(ch)) return "火";
        if (ch.matches("[土山石].*") || "坤垚坚培基堂墨城境增均坦坊塘垣峰岩嵩岳岭岚崇巍山幽逸翔翼容融轩远运韵硕磊砺佑维纬辰宇安".contains(ch)) return "土";
        return null;
    }

    private String getSurnameWuxing(String surname) {
        if (surname == null || surname.isEmpty()) return null;
        try {
            SurnameWuxing sw = getCachedSurnameWuxing(surname);
            if (sw != null) return sw.getWuxing();
        } catch (Exception e) {
            log.debug("获取姓氏五行失败: {}", surname);
        }
        return null;
    }

    /**
     * 检查名字部分是否包含姓氏中的字符（避免叠词）
     */
    private boolean containsSurnameChar(String name, String surname) {
        if (name == null || surname == null) return false;
        for (char c : surname.toCharArray()) {
            if (name.indexOf(c) >= 0) return true;
        }
        return false;
    }

    /**
     * 使用AI分析名字
     * 分析名字的来源、出处、寓意、五行等信息
     */
    @Override
    public Map<String, Object> analyzeNameByAi(String surname, String name) {
        Map<String, Object> result = new HashMap<>();
        
        if (!StringUtils.hasText(surname) || !StringUtils.hasText(name)) {
            result.put("error", "姓氏和名字不能为空");
            return result;
        }
        
        String fullName = surname + name;
        
        StringBuilder prompt = new StringBuilder();
        prompt.append("请详细分析名字\"").append(fullName).append("\"的以下信息：\n\n");
        prompt.append("1. 名字来源与出处：请说明这个名字的字分别出自哪些典故、诗词、经典文献。\n");
        prompt.append("2. 字义解析：请分别解释每个字的原始含义和在名字中的寓意。\n");
        prompt.append("3. 五行属性：请分析每个字的五行属性（金、木、水、火、土）。\n");
        prompt.append("4. 音律分析：请分析名字的读音，包括声母、韵母、声调，以及整体音律是否和谐。\n");
        prompt.append("5. 文化内涵：请说明这个名字所蕴含的文化底蕴和精神寄托。\n");
        prompt.append("6. 适用人群：请分析这个名字适合什么样的孩子使用。\n");
        prompt.append("7. 综合评分：请给出1-100分的综合评分，并说明评分理由。\n\n");
        prompt.append("请以JSON格式返回分析结果，格式如下：\n");
        prompt.append("{\n");
        prompt.append("  \"source\": \"名字来源出处说明\",\n");
        prompt.append("  \"charAnalysis\": [{\"char\":\"字\",\"originalMeaning\":\"原始含义\",\"nameMeaning\":\"名字寓意\",\"wuxing\":\"五行属性\"}],\n");
        prompt.append("  \"pronunciation\": \"音律分析说明\",\n");
        prompt.append("  \"culture\": \"文化内涵说明\",\n");
        prompt.append("  \"suitable\": \"适用人群说明\",\n");
        prompt.append("  \"score\": 评分数字,\n");
        prompt.append("  \"scoreReason\": \"评分理由\",\n");
        prompt.append("  \"summary\": \"综合评价总结\"\n");
        prompt.append("}\n");
        prompt.append("请直接返回JSON，不要包含其他文字说明。");
        
        String aiResponse = callOpenAi(prompt.toString());
        
        if (StringUtils.hasText(aiResponse)) {
            try {
                String cleanedResponse = aiResponse
                        .replace("```json", "")
                        .replace("```", "")
                        .trim();
                
                JSONObject jsonResult = JSON.parseObject(cleanedResponse);
                
                result.put("fullName", fullName);
                result.put("source", jsonResult.getString("source"));
                result.put("charAnalysis", jsonResult.getJSONArray("charAnalysis"));
                result.put("pronunciation", jsonResult.getString("pronunciation"));
                result.put("culture", jsonResult.getString("culture"));
                result.put("suitable", jsonResult.getString("suitable"));
                result.put("score", jsonResult.getInteger("score"));
                result.put("scoreReason", jsonResult.getString("scoreReason"));
                result.put("summary", jsonResult.getString("summary"));
                
                log.info("AI分析名字完成: {}", fullName);
            } catch (Exception e) {
                log.error("解析AI分析结果失败: {}", aiResponse, e);
                result.put("error", "分析结果解析失败");
                result.put("rawResponse", aiResponse);
            }
        } else {
            result.put("error", "AI分析返回为空");
        }
        
        return result;
    }
}
