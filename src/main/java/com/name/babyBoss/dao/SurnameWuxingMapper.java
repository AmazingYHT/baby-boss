package com.name.babyBoss.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.name.babyBoss.model.entity.SurnameWuxing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 姓氏五行属性Mapper
 */
@Mapper
public interface SurnameWuxingMapper extends BaseMapper<SurnameWuxing> {
    
    @Select("SELECT * FROM surname_wuxing WHERE surname = #{surname}")
    SurnameWuxing selectBySurname(String surname);
    
    @Select("SELECT * FROM surname_wuxing")
    List<SurnameWuxing> selectAll();
}