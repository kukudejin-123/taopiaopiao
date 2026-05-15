package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.MovieInfo;
import com.taopiaopiao.Mapper.MovieInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieInfoMapper movieInfoMapper;

    public List<MovieInfo> getHotMovies() {
        return movieInfoMapper.findHotMovies();
    }

    public List<MovieInfo> getUpcomingMovies() {
        return movieInfoMapper.findUpcomingMovies();
    }

    public MovieInfo getMovieById(Long id) {
        return movieInfoMapper.findById(id);
    }

    public List<MovieInfo> searchMovies(String keyword) {
        return movieInfoMapper.searchByName(keyword);
    }
}
