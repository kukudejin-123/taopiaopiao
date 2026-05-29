package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.OrderInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderInfoMapper {

    @Insert("INSERT INTO order_info(order_no, user_id, schedule_id, total_amount, status, pay_type, pay_time, coupon_id, points_used, points_earned, create_time, update_time) " +
            "VALUES(#{orderNo}, #{userId}, #{scheduleId}, #{totalAmount}, #{status}, #{payType}, #{payTime}, #{couponId}, #{pointsUsed}, #{pointsEarned}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderInfo order);

    @Select("SELECT oi.*, m.name as movie_name, c.name as cinema_name, h.hall_name, ms.start_time " +
            "FROM order_info oi " +
            "LEFT JOIN movie_schedule ms ON oi.schedule_id = ms.id " +
            "LEFT JOIN movie_info m ON ms.movie_id = m.id " +
            "LEFT JOIN cinema_info c ON ms.cinema_id = c.id " +
            "LEFT JOIN hall_info h ON ms.hall_id = h.id " +
            "WHERE oi.user_id = #{userId} AND oi.status != 4 " +
            "ORDER BY oi.create_time DESC")
    @Results({
            @Result(property = "movieName", column = "movie_name"),
            @Result(property = "cinemaName", column = "cinema_name"),
            @Result(property = "hallName", column = "hall_name"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "orderNo", column = "order_no"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "scheduleId", column = "schedule_id"),
            @Result(property = "totalAmount", column = "total_amount"),
            @Result(property = "payType", column = "pay_type"),
            @Result(property = "payTime", column = "pay_time"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "couponId", column = "coupon_id"),
            @Result(property = "pointsUsed", column = "points_used"),
            @Result(property = "pointsEarned", column = "points_earned")
    })
    List<OrderInfo> findByUserId(@Param("userId") Long userId);

    @Select("SELECT oi.*, m.name as movie_name, m.poster as movie_poster, c.name as cinema_name, h.hall_name, ms.start_time, ms.price " +
            "FROM order_info oi " +
            "LEFT JOIN movie_schedule ms ON oi.schedule_id = ms.id " +
            "LEFT JOIN movie_info m ON ms.movie_id = m.id " +
            "LEFT JOIN cinema_info c ON ms.cinema_id = c.id " +
            "LEFT JOIN hall_info h ON ms.hall_id = h.id " +
            "WHERE oi.id = #{id}")
    @Results({
            @Result(property = "movieName", column = "movie_name"),
            @Result(property = "moviePoster", column = "movie_poster"),
            @Result(property = "cinemaName", column = "cinema_name"),
            @Result(property = "hallName", column = "hall_name"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "price", column = "price"),
            @Result(property = "orderNo", column = "order_no"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "scheduleId", column = "schedule_id"),
            @Result(property = "totalAmount", column = "total_amount"),
            @Result(property = "payType", column = "pay_type"),
            @Result(property = "payTime", column = "pay_time"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "couponId", column = "coupon_id"),
            @Result(property = "pointsUsed", column = "points_used"),
            @Result(property = "pointsEarned", column = "points_earned")
    })
    OrderInfo findById(@Param("id") Long id);

    @Update("UPDATE order_info SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE order_info SET status = 1, pay_type = #{payType}, pay_time = NOW(), update_time = NOW() WHERE id = #{id} AND status = 0")
    int payOrder(@Param("id") Long id, @Param("payType") String payType);

    @Update("UPDATE order_info SET status = 2, update_time = NOW() WHERE status = 0 AND create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)")
    int cancelExpiredOrders();

    @Delete("DELETE FROM order_info WHERE id = #{id} AND status IN (0, 2)")
    int deleteById(@Param("id") Long id);

    @Delete("DELETE FROM order_info WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
