package com.name.babyBoss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.name.babyBoss.dao.NamingSessionMapper;
import com.name.babyBoss.model.entity.NamingSession;
import com.name.babyBoss.service.NamingSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NamingSessionServiceImpl implements NamingSessionService {

    private final NamingSessionMapper namingSessionMapper;

    @Override
    public NamingSession createSession(String userId, String surname, String gender,
                                        LocalDateTime birthDate, String nameSource, int nameCount) {
        NamingSession session = new NamingSession();
        session.setUserId(StringUtils.hasText(userId) ? userId : "guest_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        session.setSurname(surname);
        session.setGender(gender);
        session.setBirthDate(birthDate);
        session.setNameSource(nameSource);
        session.setNameCount(nameCount);
        session.setExpireTime(LocalDateTime.now().plusMonths(3));
        namingSessionMapper.insert(session);
        log.info("创建取名会话: sessionId={}, userId={}, nameSource={}, nameCount={}",
                session.getId(), session.getUserId(), nameSource, nameCount);
        return session;
    }

    @Override
    public Map<String, Object> getSessionsWithPage(Integer page, Integer size, String type,
                                                    String startDate, String endDate, String userId) {
        int pageNum = page != null && page > 0 ? page : 1;
        int pageSize = size != null && size > 0 ? size : 10;

        LambdaQueryWrapper<NamingSession> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingSession::getUserId, userId);
        }

        if (StringUtils.hasText(type)) {
            wrapper.eq(NamingSession::getNameSource, type);
        }

        if (StringUtils.hasText(startDate)) {
            try {
                LocalDate start = LocalDate.parse(startDate);
                wrapper.ge(NamingSession::getCreateTime, start.atStartOfDay());
            } catch (Exception e) { }
        }

        if (StringUtils.hasText(endDate)) {
            try {
                LocalDate end = LocalDate.parse(endDate);
                wrapper.le(NamingSession::getCreateTime, end.atTime(LocalTime.MAX));
            } catch (Exception e) { }
        }

        wrapper.gt(NamingSession::getExpireTime, LocalDateTime.now());
        wrapper.orderByDesc(NamingSession::getCreateTime);

        Page<NamingSession> pageParam = new Page<>(pageNum, pageSize);
        Page<NamingSession> resultPage = namingSessionMapper.selectPage(pageParam, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", resultPage.getRecords());
        result.put("total", resultPage.getTotal());
        result.put("page", pageNum);
        result.put("size", pageSize);
        result.put("totalPages", resultPage.getPages());

        log.info("查询取名会话: userId={}, type={}, page={}, size={}, total={}",
                userId, type, pageNum, pageSize, resultPage.getTotal());
        return result;
    }

    @Override
    public NamingSession getSessionById(String id, String userId) {
        LambdaQueryWrapper<NamingSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NamingSession::getId, id);
        if (StringUtils.hasText(userId)) {
            wrapper.eq(NamingSession::getUserId, userId);
        }
        return namingSessionMapper.selectOne(wrapper);
    }
}
