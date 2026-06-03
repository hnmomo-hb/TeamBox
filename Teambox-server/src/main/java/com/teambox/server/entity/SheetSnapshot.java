package com.teambox.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sheet_snapshot")
public class SheetSnapshot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resourceId;
    private Integer versionNumber;
    private String sheetJson;
    private Long creatorId;
    private LocalDateTime createTime;
}
