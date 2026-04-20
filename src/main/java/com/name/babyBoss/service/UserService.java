package com.name.babyBoss.service;

import com.name.babyBoss.model.entity.User;
import com.name.babyBoss.model.entity.NamingRecord;
import com.name.babyBoss.model.vo.UserVO;
import java.util.List;

public interface UserService {
    User loginOrRegister(String usernameOrPhone);
    User getUserById(String id);
    UserVO convertToVO(User user);
    List<NamingRecord> getUserNamingRecords(String userId);
}