package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.teambox.server.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource")
public class Resource extends BaseEntity {

    private Long spaceId;
    private Long parentId;
    private String name;
    private String type;
    private Double sortOrder;
    private Long creatorId;
}
