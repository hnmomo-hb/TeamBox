package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doc_template")
public class DocTemplate extends com.teambox.server.common.BaseEntity {
    private String name;
    private String description;
    private String category;
    private String coverImage;
    private String contentJson;
    private String type;
    private Integer scope;
    private Long spaceId;
    private Integer useCount;
    private Long creatorId;
}
