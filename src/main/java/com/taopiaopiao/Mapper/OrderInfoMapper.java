package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.OrderInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderInfoMapper {

    @Insert("INSERT INTO order_info(order_no, user_id, schedule_id, total_amount, status, pay_type, pay_time, create_time) " +
            "VALUES(#{orderNo}, #{userId}, #{scheduleId}, #{totalAmount}, #{status}, #{payType}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderInfo order);

    @Select("SELECT o.*, m.name AS movie_name, c.name AS cinema_name, h.hall_name, s.start_time " +
            "FROM order_info o " +
            "JOIN movie_schedule s ON o.schedule_id=s.id " +
            "JOIN movie_info m ON s.movie_id=m.id " +
            "JOIN cinema_info c ON s.cinema_id=c.id " +
            "JOIN hall_info h ON s.hall_id=h.id " +
            "WHERE o.user_id=#{userId} " +
            "ORDER BY o.create_time DESC")
    @Results({
        @Result(column = "movie_name", property = "movieName"),
        @Result(column = "cinema_name", property = "cinemaName"),
        @Result(column = "hall_name", property = "hallName"),
        @Result(column = "start_time", property = "startTime")
    })
    List<OrderInfo> findByUserId(@Param("userId") Long userId);

    @Select("SELECT o.*, m.name AS movie_name, c.name AS cinema_name, h.hall_name, s.start_time " +
            "FROM order_info o " +
            "JOIN movie_schedule s ON o.schedule_id=s.id " +
            "JOIN movie_info m ON s.movie_id=m.id " +
            "JOIN cinema_info c ON s.cinema_id=c.id " +
            "JOIN hall_info h ON s.hall_id=h.id " +
            "WHERE o.id=#{id}")
    @Results({
        @Result(column = "movie_name", property = "movieName"),
        @Result(column = "cinema_name", property = "cinemaName"),
        @Result(column = "hall_name", property = "hallName"),
        @Result(column = "start_time", property = "startTime")
    })
    OrderInfo findById(@Param("id") Long id);
}
