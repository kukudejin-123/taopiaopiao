package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.SeatInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeatInfoMapper {

    @Select("SELECT * FROM seat_info WHERE hall_id=#{hallId} AND status=1 ORDER BY row_no, col_no")
    List<SeatInfo> findByHallId(@Param("hallId") Long hallId);

    @Select("SELECT os.seat_id FROM order_seat os " +
            "JOIN order_info o ON os.order_id=o.id " +
            "WHERE o.schedule_id=#{scheduleId} AND o.status IN (0,1)")
    List<Long> findSoldSeatIdsByScheduleId(@Param("scheduleId") Long scheduleId);
}
