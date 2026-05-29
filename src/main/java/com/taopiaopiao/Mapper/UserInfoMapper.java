package com.taopiaopiao.Mapper;

import com.taopiaopiao.Entity.UserInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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

    @Update("UPDATE user_info SET points = points + #{points} WHERE id = #{id}")
    int addPoints(@Param("id") Long id, @Param("points") int points);

    @Update("UPDATE user_info SET points = points - #{points} WHERE id = #{id} AND points >= #{points}")
    int deductPoints(@Param("id") Long id, @Param("points") int points);

    @Update("UPDATE user_info SET points = 0 WHERE id = #{id}")
    int resetPoints(@Param("id") Long id);
}
