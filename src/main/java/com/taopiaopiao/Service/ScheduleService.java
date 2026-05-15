package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.MovieSchedule;
import com.taopiaopiao.Mapper.MovieScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private MovieScheduleMapper movieScheduleMapper;

    public List<MovieSchedule> getSchedulesByMovieId(Long movieId) {
        return movieScheduleMapper.findByMovieId(movieId);
    }

    public MovieSchedule getScheduleById(Long id) {
        return movieScheduleMapper.findById(id);
    }

    public List<MovieSchedule> getSchedulesByCinemaId(Long cinemaId) {
        return movieScheduleMapper.findByCinemaId(cinemaId);
    }
}
