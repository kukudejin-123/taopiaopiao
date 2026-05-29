package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.CouponInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CouponInfoMapper {

    @Select("SELECT c.*, uc.id AS user_coupon_id, uc.status AS user_coupon_status " +
            "FROM coupon_info c " +
            "JOIN user_coupon uc ON c.id = uc.coupon_id " +
            "WHERE uc.user_id = #{userId} AND uc.status = 0 " +
            "AND c.start_time <= NOW() AND c.end_time >= NOW() AND c.status = 1 " +
            "ORDER BY c.discount DESC")
    @Results({
            @Result(column = "min_amount", property = "minAmount"),
            @Result(column = "total_count", property = "totalCount"),
            @Result(column = "remain_count", property = "remainCount"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime"),
            @Result(column = "user_coupon_id", property = "userCouponId"),
            @Result(column = "user_coupon_status", property = "userCouponStatus")
    })
    List<CouponInfo> findAvailableByUserId(@Param("userId") Long userId);

    @Select("SELECT c.*, uc.id AS user_coupon_id, uc.status AS user_coupon_status " +
            "FROM coupon_info c " +
            "JOIN user_coupon uc ON c.id = uc.coupon_id " +
            "WHERE uc.id = #{userCouponId}")
    @Results({
            @Result(column = "min_amount", property = "minAmount"),
            @Result(column = "total_count", property = "totalCount"),
            @Result(column = "remain_count", property = "remainCount"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime"),
            @Result(column = "user_coupon_id", property = "userCouponId"),
            @Result(column = "user_coupon_status", property = "userCouponStatus")
    })
    CouponInfo findByUserCouponId(@Param("userCouponId") Long userCouponId);

    @Select("SELECT * FROM coupon_info WHERE id = #{id}")
    @Results({
            @Result(column = "min_amount", property = "minAmount"),
            @Result(column = "total_count", property = "totalCount"),
            @Result(column = "remain_count", property = "remainCount"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime")
    })
    CouponInfo findById(@Param("id") Long id);

    @Insert("INSERT INTO coupon_info(name, type, discount, min_amount, total_count, remain_count, start_time, end_time, status, created_at) " +
            "VALUES(#{name}, #{type}, #{discount}, #{minAmount}, #{totalCount}, #{remainCount}, #{startTime}, #{endTime}, 1, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CouponInfo coupon);

    @Update("UPDATE user_coupon SET status = 1, used_at = NOW() WHERE id = #{userCouponId}")
    int useCoupon(@Param("userCouponId") Long userCouponId);

    @Insert("INSERT INTO user_coupon(user_id, coupon_id, status, created_at) " +
            "VALUES(#{userId}, #{couponId}, 0, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int grantToUser(@Param("userId") Long userId, @Param("couponId") Long couponId);

    @Select("SELECT COUNT(*) FROM user_coupon WHERE user_id = #{userId} AND status = 0")
    int countAvailableByUserId(@Param("userId") Long userId);

    @Update("UPDATE user_coupon SET status = 0, used_at = NULL WHERE id = #{userCouponId}")
    int refundCoupon(@Param("userCouponId") Long userCouponId);

    @Update("UPDATE user_coupon SET status = 0, used_at = NULL WHERE user_id = #{userId} AND status = 1")
    int refundAllByUserId(@Param("userId") Long userId);

    @Select("SELECT c.*, uc.id AS user_coupon_id, uc.status AS user_coupon_status " +
            "FROM coupon_info c " +
            "JOIN user_coupon uc ON c.id = uc.coupon_id " +
            "WHERE uc.user_id = #{userId} " +
            "ORDER BY uc.status ASC, c.end_time ASC")
    @Results({
            @Result(column = "min_amount", property = "minAmount"),
            @Result(column = "total_count", property = "totalCount"),
            @Result(column = "remain_count", property = "remainCount"),
            @Result(column = "start_time", property = "startTime"),
            @Result(column = "end_time", property = "endTime"),
            @Result(column = "user_coupon_id", property = "userCouponId"),
            @Result(column = "user_coupon_status", property = "userCouponStatus")
    })
    List<CouponInfo> findAllByUserId(@Param("userId") Long userId);
}
