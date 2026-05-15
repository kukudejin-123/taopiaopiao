package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.OrderSeat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderSeatMapper {

    @Insert("INSERT INTO order_seat(order_id, seat_id, price, status, create_time) " +
            "VALUES(#{orderId}, #{seatId}, #{price}, #{status}, NOW())")
    int insert(OrderSeat orderSeat);

    @Select("SELECT os.*, si.row_no, si.col_no " +
            "FROM order_seat os JOIN seat_info si ON os.seat_id=si.id " +
            "WHERE os.order_id=#{orderId}")
    List<OrderSeat> findByOrderId(@Param("orderId") Long orderId);
}
