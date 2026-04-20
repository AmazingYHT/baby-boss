package com.name.babyBoss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.name.babyBoss.model.entity.SurnameName;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SurnameNameMapper extends BaseMapper<SurnameName> {
    List<SurnameName> selectBySurname(@Param("surname") String surname);
}
