package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.HallInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HallInfoMapper {

    @Select("SELECT * FROM hall_info WHERE cinema_id=#{cinemaId} AND status=1")
    List<HallInfo> findByCinemaId(Long cinemaId);

    @Select("SELECT * FROM hall_info WHERE id=#{id}")
    HallInfo findById(Long id);
}
