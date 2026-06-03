package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.teambox.server.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("space")
public class Space extends BaseEntity {

    private String name;
    private String description;
    private String icon;
    private Integer visibility;
    private Long creatorId;
}
