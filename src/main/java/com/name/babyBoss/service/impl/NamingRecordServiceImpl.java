package com.name.babyBoss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.name.babyBoss.config.NamingConfig;
import com.name.babyBoss.dao.NamingRecordMapper;
import com.name.babyBoss.dao.NamingSessionMapper;
import com.name.babyBoss.model.entity.NamingRecord;
import com.name.babyBoss.model.entity.NamingSession;
import com.name.babyBoss.model.vo.NamingResultVO;
import com.name.babyBoss.service.NamingRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NamingRecordServiceImpl implements NamingRecordService {

    private final NamingRecordMapper namingRecordMapper;
    private final NamingSessionMapper namingSessionMapper;
    private final NamingConfig namingConfig;

    @Override
    public void saveRecord(NamingRecord record) {
        record.setExpireTime(LocalDateTime.now().plusMonths(namingConfig.getRecordExpireMonths()));
        record.setIsFavorited(1);
        if (!StringUtils.hasText(record.getUserId())) {
            record.setUserId("guest_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8));
            record.setIsFavorited(0);
        }
        namingRecordMapper.insert(record);
        log.info("保存取名记录成功: childName={}, userId={}", record.getChildName(), record.getUserId());
    }

    @Override
    @Transactional
    public String batchSaveRecords(List<NamingResultVO> results, String surname, String gender,
                                   LocalDateTime birthDate, String nameSource, String userId) {
        if (results == null || results.isEmpty()) return null;

        String actualUserId = StringUtils.hasText(userId) ? userId : "guest_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        // 1. 创建会话记录
        NamingSession session = new NamingSession();
        session.setUserId(actualUserId);
        session.setSurname(surname);
        session.setGender(gender);
        session.setBirthDate(birthDate);
        session.setNameSource(nameSource);
        session.setNameCount(results.size());
        session.setExpireTime(LocalDateTime.now().plusMonths(namingConfig.getRecordExpireMonths()));
        namingSessionMapper.insert(session);

        // 2. 批量创建名字记录
        for (NamingResultVO vo : results) {
            NamingRecord record = new NamingRecord();
            record.setSessionId(session.getId());
            record.setUserId(actualUserId);
            record.setChildName(vo.getChildName());
            record.setGender(gender);
            record.setBirthDate(birthDate);
            record.setNameSource(StringUtils.hasText(vo.getNameSource()) ? vo.getNameSource() : nameSource);
            record.setNameMeaning(vo.getNameMeaning());
            record.setNameCharDetails(vo.getNameCharDetails());
            record.setNameWuxingSupplement(vo.getNameWuxingSupplement());
            record.setSurnameWuxing(vo.getSurnameWuxing());
            record.setScore(vo.getScore());
            record.setWuxingResult(vo.getWuxingResult());
            record.setWuxingLack(vo.getWuxingLack());
            record.setBazi(vo.getBazi());
            record.setIsFavorited(0);
            record.setExpireTime(LocalDateTime.now().plusMonths(namingConfig.getRecordExpireMonths()));
            namingRecordMapper.insert(record);
        }

        log.info("批量保存取名记录成功: sessionId={}, 共{}条, nameSource={}, userId={}",
                session.getId(), results.size(), nameSource, actualUserId);
        return session.getId();
    }

    @Override
    public List<NamingRecord> getUserRecords(String userId) {
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getUserId, userId)
                .gt(NamingRecord::getExpireTime, LocalDateTime.now());
        wrapper.orderByDesc(NamingRecord::getCreateTime);
        return namingRecordMapper.selectList(wrapper);
    }

    @Override
    public void deleteExpiredRecords() {
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(NamingRecord::getExpireTime, LocalDateTime.now());
        namingRecordMapper.delete(wrapper);
    }

    @Override
    public void deleteRecord(String id, String userId) {
        if (!StringUtils.hasText(id)) return;
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getId, id);
        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingRecord::getUserId, userId);
        }
        namingRecordMapper.delete(wrapper);
    }

    @Override
    public Map<String, Object> getRecordsWithPage(Integer page, Integer size, String type,
                                                   String startDate, String endDate, String userId) {
        int pageNum = page != null && page > 0 ? page : 1;
        int pageSize = size != null && size > 0 ? size : 10;

        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingRecord::getUserId, userId);
        }

        if (StringUtils.hasText(type)) {
            wrapper.eq(NamingRecord::getNameSource, type);
        }

        if (StringUtils.hasText(startDate)) {
            try {
                LocalDate start = LocalDate.parse(startDate);
                wrapper.ge(NamingRecord::getCreateTime, start.atStartOfDay());
            } catch (Exception e) { }
        }

        if (StringUtils.hasText(endDate)) {
            try {
                LocalDate end = LocalDate.parse(endDate);
                wrapper.le(NamingRecord::getCreateTime, end.atTime(LocalTime.MAX));
            } catch (Exception e) { }
        }

        wrapper.gt(NamingRecord::getExpireTime, LocalDateTime.now());
        wrapper.orderByDesc(NamingRecord::getCreateTime);

        Page<NamingRecord> pageParam = new Page<>(pageNum, pageSize);
        Page<NamingRecord> resultPage = namingRecordMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", resultPage.getRecords());
        result.put("total", resultPage.getTotal());
        result.put("page", pageNum);
        result.put("size", pageSize);
        result.put("totalPages", resultPage.getPages());

        log.info("查询取名记录: userId={}, type={}, page={}, size={}, total={}",
                userId, type, pageNum, pageSize, resultPage.getTotal());
        return result;
    }

    @Override
    public NamingRecord getRecordById(String id, String userId) {
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getId, id);
        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingRecord::getUserId, userId);
        }
        return namingRecordMapper.selectOne(wrapper);
    }

    @Override
    public void toggleFavorite(String id, String userId) {
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getId, id);
        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingRecord::getUserId, userId);
        }
        NamingRecord record = namingRecordMapper.selectOne(wrapper);
        if (record != null) {
            int newStatus = record.getIsFavorited() == 1 ? 0 : 1;
            record.setIsFavorited(newStatus);
            namingRecordMapper.updateById(record);
            log.info("切换收藏状态: id={}, userId={}, isFavorited={}", id, userId, newStatus);
        }
    }

    @Override
    public List<NamingRecord> getRecordsBySessionId(String sessionId) {
        LambdaQueryWrapper<NamingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingRecord::getSessionId, sessionId);
        wrapper.orderByDesc(NamingRecord::getScore);
        return namingRecordMapper.selectList(wrapper);
    }
}
