package com.teambox.server.dto;

import lombok.Data;

@Data
public class MemberAddRequest {
    private Long userId;
    private Integer role;
}
