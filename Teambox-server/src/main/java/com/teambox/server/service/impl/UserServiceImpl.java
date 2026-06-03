package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.User;
import com.teambox.server.mapper.UserMapper;
import com.teambox.server.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<User> listAll() {
        return userMapper.selectList(null);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }

    @Override
    public List<User> searchUsers(String keyword, Long excludeUserId) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        w.and(wr -> wr.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        w.ne(User::getId, excludeUserId);
        w.last("LIMIT 20");
        return userMapper.selectList(w);
    }
}
