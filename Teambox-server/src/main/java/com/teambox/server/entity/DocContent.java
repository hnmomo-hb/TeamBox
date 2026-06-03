package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("doc_content")
public class DocContent {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resourceId;
    private String contentJson;
    private String plainText;
    private Integer versionNumber;
    private Long creatorId;
    private LocalDateTime createTime;
}
