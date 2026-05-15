package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.MovieSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MovieScheduleMapper {

    @Select("SELECT s.*, c.name AS cinema_name, h.hall_name, m.name AS movie_name " +
            "FROM movie_schedule s " +
            "JOIN cinema_info c ON s.cinema_id=c.id " +
            "JOIN hall_info h ON s.hall_id=h.id " +
            "JOIN movie_info m ON s.movie_id=m.id " +
            "WHERE s.movie_id=#{movieId} AND s.status=1 AND s.start_time > NOW() " +
            "ORDER BY s.start_time ASC")
    @Results({
        @Result(column = "cinema_name", property = "cinemaName"),
        @Result(column = "hall_name", property = "hallName"),
        @Result(column = "movie_name", property = "movieName")
    })
    List<MovieSchedule> findByMovieId(@Param("movieId") Long movieId);

    @Select("SELECT s.*, c.name AS cinema_name, h.hall_name, m.name AS movie_name " +
            "FROM movie_schedule s " +
            "JOIN cinema_info c ON s.cinema_id=c.id " +
            "JOIN hall_info h ON s.hall_id=h.id " +
            "JOIN movie_info m ON s.movie_id=m.id " +
            "WHERE s.id=#{id}")
    @Results({
        @Result(column = "cinema_name", property = "cinemaName"),
        @Result(column = "hall_name", property = "hallName"),
        @Result(column = "movie_name", property = "movieName")
    })
    MovieSchedule findById(@Param("id") Long id);

    @Select("SELECT s.*, c.name AS cinema_name, h.hall_name, m.name AS movie_name, " +
            "m.poster, m.category, m.description " +
            "FROM movie_schedule s " +
            "JOIN cinema_info c ON s.cinema_id=c.id " +
            "JOIN hall_info h ON s.hall_id=h.id " +
            "JOIN movie_info m ON s.movie_id=m.id " +
            "WHERE s.cinema_id=#{cinemaId} AND s.status=1 AND s.start_time > NOW() " +
            "ORDER BY m.name, s.start_time ASC")
    @Results({
        @Result(column = "cinema_name", property = "cinemaName"),
        @Result(column = "hall_name", property = "hallName"),
        @Result(column = "movie_name", property = "movieName")
    })
    List<MovieSchedule> findByCinemaId(@Param("cinemaId") Long cinemaId);
}
