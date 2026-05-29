package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.OrderSeat;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderSeatMapper {

    @Insert("INSERT INTO order_seat(order_id, seat_id, price, status, create_time) VALUES(#{orderId}, #{seatId}, #{price}, 1, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderSeat orderSeat);

    @Select("SELECT os.*, s.row_no, s.col_no FROM order_seat os LEFT JOIN seat_info s ON os.seat_id = s.id WHERE os.order_id = #{orderId}")
    @Results({
            @Result(property = "orderId", column = "order_id"),
            @Result(property = "seatId", column = "seat_id"),
            @Result(property = "rowNo", column = "row_no"),
            @Result(property = "colNo", column = "col_no")
    })
    List<OrderSeat> findByOrderId(@Param("orderId") Long orderId);

    @Delete("DELETE FROM order_seat WHERE order_id = #{orderId}")
    int deleteByOrderId(@Param("orderId") Long orderId);

    @Delete("DELETE FROM order_seat WHERE order_id IN (SELECT id FROM order_info WHERE user_id = #{userId})")
    int deleteByUserId(@Param("userId") Long userId);
}
