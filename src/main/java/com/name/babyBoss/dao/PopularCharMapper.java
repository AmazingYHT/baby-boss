package com.name.babyBoss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.name.babyBoss.model.entity.PopularChar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PopularCharMapper extends BaseMapper<PopularChar> {
    List<PopularChar> selectByGender(@Param("gender") String gender);
    List<PopularChar> selectTopByPopularity(@Param("limit") int limit);
}
