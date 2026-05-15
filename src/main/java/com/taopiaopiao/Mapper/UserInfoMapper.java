package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.UserInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserInfoMapper {

    @Select("SELECT * FROM user_info WHERE phone=#{phone} AND status=1")
    UserInfo findByPhone(String phone);

    @Select("SELECT * FROM user_info WHERE id=#{id}")
    UserInfo findById(Long id);

    @Insert("INSERT INTO user_info(phone, nickname, status, created_at) " +
            "VALUES(#{phone}, #{nickname}, 1, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserInfo user);
}
