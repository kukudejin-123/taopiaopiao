package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.SeatInfo;
import com.taopiaopiao.Mapper.SeatInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatService {

    @Autowired
    private SeatInfoMapper seatInfoMapper;

    public List<SeatInfo> getSeatsByHallId(Long hallId) {
        return seatInfoMapper.findByHallId(hallId);
    }

    public List<Long> getSoldSeatIds(Long scheduleId) {
        return seatInfoMapper.findSoldSeatIdsByScheduleId(scheduleId);
    }
}
