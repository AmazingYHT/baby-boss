package com.name.babyBoss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.name.babyBoss.model.entity.NamingRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NamingRecordMapper extends BaseMapper<NamingRecord> {
    int deleteExpired();
}
