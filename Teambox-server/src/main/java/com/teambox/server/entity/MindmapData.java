package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mindmap_data")
public class MindmapData {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resourceId;
    private String mindJson;
    private Long creatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
