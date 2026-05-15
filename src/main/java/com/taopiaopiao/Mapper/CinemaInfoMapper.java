package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.CinemaInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CinemaInfoMapper {

    @Select("SELECT * FROM cinema_info WHERE status=1 ORDER BY id")
    List<CinemaInfo> findAll();

    @Select("SELECT * FROM cinema_info WHERE id=#{id}")
    CinemaInfo findById(Long id);

    @Select("SELECT * FROM cinema_info WHERE status=1 AND name LIKE CONCAT('%',#{keyword},'%')")
    List<CinemaInfo> searchByName(String keyword);
}
