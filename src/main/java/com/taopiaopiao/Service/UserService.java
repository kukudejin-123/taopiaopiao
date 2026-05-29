package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.UserInfo;
import com.taopiaopiao.Mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserInfoMapper userInfoMapper;

    public UserInfo findOrCreateUser(String phone) {
        UserInfo user = userInfoMapper.findByPhone(phone);
        if (user == null) {
            user = new UserInfo();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(phone.length() - 4));
            userInfoMapper.insert(user);
        }
        return user;
    }

    public UserInfo getUserByPhone(String phone) {
        return userInfoMapper.findByPhone(phone);
    }

    public UserInfo getUserById(Long id) {
        return userInfoMapper.findById(id);
    }

    public void addPoints(Long userId, int points) {
        userInfoMapper.addPoints(userId, points);
    }

    public void deductPoints(Long userId, int points) {
        userInfoMapper.deductPoints(userId, points);
    }
}
