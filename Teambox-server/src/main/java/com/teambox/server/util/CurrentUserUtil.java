package com.teambox.server.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.User;
import com.teambox.server.mapper.UserMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserUtil {

    private final UserMapper userMapper;

    public CurrentUserUtil(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }
}
