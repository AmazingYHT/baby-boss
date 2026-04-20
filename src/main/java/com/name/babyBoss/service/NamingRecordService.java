package com.name.babyBoss.service;

import com.name.babyBoss.model.entity.NamingRecord;
import com.name.babyBoss.model.vo.NamingResultVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface NamingRecordService {
    void saveRecord(NamingRecord record);

    /** 批量保存取名记录，返回会话ID */
    String batchSaveRecords(List<NamingResultVO> results, String surname, String gender, LocalDateTime birthDate, String nameSource, String userId);

    List<NamingRecord> getUserRecords(String userId);
    void deleteExpiredRecords();

    void deleteRecord(String id, String userId);
    Map<String, Object> getRecordsWithPage(Integer page, Integer size, String type, String startDate, String endDate, String userId);
    NamingRecord getRecordById(String id, String userId);
    void toggleFavorite(String id, String userId);

    /** 根据会话ID获取所有名字记录 */
    List<NamingRecord> getRecordsBySessionId(String sessionId);
}
