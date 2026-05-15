package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.MovieInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MovieInfoMapper {

    @Select("SELECT * FROM movie_info WHERE is_hot=1 AND status=1 ORDER BY release_time DESC")
    List<MovieInfo> findHotMovies();

    @Select("SELECT * FROM movie_info WHERE is_hot=0 AND status=1 AND release_time > CURDATE() ORDER BY release_time ASC")
    List<MovieInfo> findUpcomingMovies();

    @Select("SELECT * FROM movie_info WHERE id=#{id}")
    MovieInfo findById(Long id);

    @Select("SELECT * FROM movie_info WHERE status=1 AND name LIKE CONCAT('%',#{keyword},'%')")
    List<MovieInfo> searchByName(String keyword);
}
