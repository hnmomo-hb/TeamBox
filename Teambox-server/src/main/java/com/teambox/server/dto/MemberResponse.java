package com.teambox.server.dto;

import lombok.Data;

@Data
public class MemberResponse {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Integer role;
}
