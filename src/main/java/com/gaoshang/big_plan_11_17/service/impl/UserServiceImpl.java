package com.gaoshang.big_plan_11_17.service.impl;

import com.gaoshang.big_plan_11_17.mapper.UserMapper;
import com.gaoshang.big_plan_11_17.pojo.User;
import com.gaoshang.big_plan_11_17.service.UserService;
import com.gaoshang.big_plan_11_17.utils.Md5Util;
import com.gaoshang.big_plan_11_17.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Override
    public User findByUserName(String username) {
        User u = userMapper.findByUserName(username);
        return u;
    }

    @Override
    public void register(String username, String password) {
        //加密
        String md5String = Md5Util.getMD5String(password);
        //添加
        userMapper.add(username,md5String);
    }

    @Override
    public void update(User user) {
        // 更新对象只属于当前登录用户，不能信任前端提交的其他用户 id。
        Map<String, Object> claims = ThreadLocalUtil.get();
        user.setId((Integer) claims.get("id"));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    public void updateAvatar(String avatarUrl) {
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer id = (Integer) map.get("id");
        userMapper.updateAvatar(avatarUrl,id);
    }

    @Override
    public void updatePwd(String newPwd) {
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer id = (Integer) map.get("id");
        userMapper.updatePwd(Md5Util.getMD5String(newPwd),id);
    }


}
