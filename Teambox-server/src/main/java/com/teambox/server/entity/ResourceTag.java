package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("resource_tag")
public class ResourceTag {

    private Long resourceId;
    private Long tagId;
}
