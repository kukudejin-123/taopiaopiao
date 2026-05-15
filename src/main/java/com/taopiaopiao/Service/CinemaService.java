package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.CinemaInfo;
import com.taopiaopiao.Mapper.CinemaInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CinemaService {

    @Autowired
    private CinemaInfoMapper cinemaInfoMapper;

    public List<CinemaInfo> getAllCinemas() {
        return cinemaInfoMapper.findAll();
    }

    public CinemaInfo getCinemaById(Long id) {
        return cinemaInfoMapper.findById(id);
    }

    public List<CinemaInfo> searchCinemas(String keyword) {
        return cinemaInfoMapper.searchByName(keyword);
    }
}
