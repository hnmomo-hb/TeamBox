package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("table_schema")
public class TableSchema {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resourceId;
    private String fieldDefinitionsJson;
    private LocalDateTime updateTime;
}
