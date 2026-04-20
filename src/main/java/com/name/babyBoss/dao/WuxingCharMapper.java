package com.name.babyBoss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.name.babyBoss.model.entity.WuxingChar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WuxingCharMapper extends BaseMapper<WuxingChar> {

    @Select("SELECT * FROM wuxing_char WHERE wuxing = #{wuxing} ORDER BY popularity DESC")
    List<WuxingChar> selectByWuxing(@Param("wuxing") String wuxing);

    @Select("SELECT * FROM wuxing_char WHERE gender = #{gender} ORDER BY popularity DESC LIMIT #{limit}")
    List<WuxingChar> selectByGender(@Param("gender") String gender, @Param("limit") int limit);
}
