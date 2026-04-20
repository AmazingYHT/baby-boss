package com.name.babyBoss.ctrl;

import com.name.babyBoss.common.TokenUtil;
import com.name.babyBoss.model.dto.AiNamingRequest;
import com.name.babyBoss.model.dto.SurnameNamingRequest;
import com.name.babyBoss.model.dto.WuxingNamingRequest;
import com.name.babyBoss.model.entity.NamingRecord;
import com.name.babyBoss.model.entity.NamingSession;
import com.name.babyBoss.model.entity.PopularChar;
import com.name.babyBoss.model.vo.basic.MyResponse;
import com.name.babyBoss.model.vo.NamingResultVO;
import com.name.babyBoss.service.AiNamingService;
import com.name.babyBoss.service.NamingRecordService;
import com.name.babyBoss.service.NamingSessionService;
import com.name.babyBoss.service.PopularCharService;
import com.name.babyBoss.service.SurnameNamingService;
import com.name.babyBoss.service.WuxingNamingService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 取名控制器
 */
@RestController
@RequestMapping("/api/naming")
public class NamingController {

    @Resource
    private WuxingNamingService wuxingNamingService;

    @Resource
    private AiNamingService aiNamingService;

    @Resource
    private SurnameNamingService surnameNamingService;

    @Resource
    private PopularCharService popularCharService;

    @Resource
    private NamingRecordService namingRecordService;

    @Resource
    private NamingSessionService namingSessionService;

    // ==================== 五行取名 ====================

    @PostMapping("/wuxing/analyze")
    public MyResponse<Map<String, Object>> analyzeWuxing(@RequestBody WuxingNamingRequest request) {
        Map<String, Object> result = wuxingNamingService.analyzeWuxing(request);
        return MyResponse.newInstance(result);
    }

    @PostMapping("/wuxing/generate")
    public MyResponse<List<NamingResultVO>> generateByWuxing(@RequestBody WuxingNamingRequest request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        List<NamingResultVO> results = wuxingNamingService.generateNamesByWuxing(request);
        namingRecordService.batchSaveRecords(results, request.getSurname(),
                request.getGender() != null ? (request.getGender() == 1 ? "男" : "女") : null,
                request.getBirthDateTime(), "wuxing", userId);
        return MyResponse.newInstance(results);
    }

    // ==================== AI取名 ====================

    @PostMapping("/ai/generate")
    public MyResponse<List<NamingResultVO>> generateByAi(@RequestBody AiNamingRequest request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        List<NamingResultVO> results = aiNamingService.generateNamesByAi(request);
        namingRecordService.batchSaveRecords(results, request.getSurname(),
                request.getGender() != null ? (request.getGender() == 1 ? "男" : "女") : null,
                request.getBirthDateTime(), "ai", userId);
        return MyResponse.newInstance(results);
    }

    @GetMapping("/ai/analyze")
    public MyResponse<Map<String, Object>> analyzeNameByAi(@RequestParam String surname, @RequestParam String name) {
        Map<String, Object> result = aiNamingService.analyzeNameByAi(surname, name);
        return MyResponse.newInstance(result);
    }

    // ==================== 姓氏取名 ====================

    @PostMapping("/surname/generate")
    public MyResponse<List<NamingResultVO>> generateBySurname(@Valid @RequestBody SurnameNamingRequest request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        List<NamingResultVO> results = surnameNamingService.generateNamesBySurname(request);
        namingRecordService.batchSaveRecords(results, request.getSurname(),
                request.getGender() != null ? (request.getGender() == 1 ? "男" : "女") : null,
                null, "surname", userId);
        return MyResponse.newInstance(results);
    }

    // ==================== 流行字库 ====================

    @GetMapping("/popular/chars")
    public MyResponse<List<PopularChar>> getPopularChars(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<PopularChar> popularChars = popularCharService.getPopularChars(year, limit);
        return MyResponse.newInstance(popularChars);
    }

    @GetMapping("/popular/names")
    public MyResponse<List<Map<String, Object>>> getPopularNames(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<Map<String, Object>> popularNames = popularCharService.getPopularNames(year, limit);
        return MyResponse.newInstance(popularNames);
    }

    // ==================== 取名会话 ====================

    /**
     * 获取取名会话列表（每次取名合并为一条记录）
     */
    @GetMapping("/sessions")
    public MyResponse<Map<String, Object>> getSessions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        Map<String, Object> result = namingSessionService.getSessionsWithPage(page, size, type, startDate, endDate, userId);
        return MyResponse.newInstance(result);
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/sessions/{id}")
    public MyResponse<NamingSession> getSessionById(@PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        NamingSession session = namingSessionService.getSessionById(id, userId);
        return MyResponse.newInstance(session);
    }

    /**
     * 获取会话下的所有名字记录
     */
    @GetMapping("/sessions/{id}/records")
    public MyResponse<List<NamingRecord>> getSessionRecords(@PathVariable String id) {
        List<NamingRecord> records = namingRecordService.getRecordsBySessionId(id);
        return MyResponse.newInstance(records);
    }

    // ==================== 单条记录操作 ====================

    @GetMapping("/records")
    public MyResponse<Map<String, Object>> getNamingRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        Map<String, Object> result = namingRecordService.getRecordsWithPage(page, size, type, startDate, endDate, userId);
        return MyResponse.newInstance(result);
    }

    @PostMapping("/records/save")
    public MyResponse<Void> saveNamingRecord(@RequestBody NamingRecord record,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        record.setUserId(userId);
        namingRecordService.saveRecord(record);
        return MyResponse.newInstance();
    }

    @DeleteMapping("/records/{id}")
    public MyResponse<Void> deleteNamingRecord(@PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        namingRecordService.deleteRecord(id, userId);
        return MyResponse.newInstance();
    }

    @GetMapping("/records/{id}")
    public MyResponse<NamingRecord> getRecordById(@PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        NamingRecord record = namingRecordService.getRecordById(id, userId);
        return MyResponse.newInstance(record);
    }

    @PostMapping("/records/{id}/favorite")
    public MyResponse<Void> toggleFavorite(@PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        String userId = TokenUtil.getUserId(token);
        TokenUtil.refresh(token);
        namingRecordService.toggleFavorite(id, userId);
        return MyResponse.newInstance();
    }
}
