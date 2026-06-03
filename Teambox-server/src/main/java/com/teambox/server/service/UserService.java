package com.teambox.server.service;

import com.teambox.server.entity.User;

import java.util.List;

public interface UserService {

    List<User> listAll();

    User findByUsername(String username);
    List<User> searchUsers(String keyword, Long excludeUserId);
}
