package com.name.babyBoss.service;

import com.name.babyBoss.model.dto.SurnameNamingRequest;
import com.name.babyBoss.model.vo.NamingResultVO;
import java.util.List;

public interface SurnameNamingService {
    List<NamingResultVO> generateNamesBySurname(SurnameNamingRequest request);
}