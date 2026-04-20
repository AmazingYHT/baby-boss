package com.name.babyBoss.service;

import com.name.babyBoss.model.entity.NamingSession;
import java.time.LocalDateTime;
import java.util.Map;

public interface NamingSessionService {

    NamingSession createSession(String userId, String surname, String gender,
                                LocalDateTime birthDate, String nameSource, int nameCount);

    Map<String, Object> getSessionsWithPage(Integer page, Integer size, String type,
                                            String startDate, String endDate, String userId);

    NamingSession getSessionById(String id, String userId);
}
