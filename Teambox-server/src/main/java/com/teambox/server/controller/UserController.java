package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.service.UserService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final CurrentUserUtil currentUserUtil;

    public UserController(UserService userService, CurrentUserUtil currentUserUtil) {
        this.userService = userService;
        this.currentUserUtil = currentUserUtil;
    }

    @GetMapping("/search")
    public Result<List<Map<String,Object>>> search(@RequestParam String keyword) {
        Long excludeId = currentUserUtil.getCurrentUserId();
        return Result.success(userService.searchUsers(keyword, excludeId).stream().map(u -> {
            Map<String,Object> m = new HashMap<>();
            m.put("id",u.getId()); m.put("username",u.getUsername());
            m.put("nickname",u.getNickname()); m.put("avatar",u.getAvatar());
            m.put("email",u.getEmail());
            return m;
        }).collect(Collectors.toList()));
    }
}
