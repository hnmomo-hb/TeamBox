package com.teambox.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teambox.server.entity.MindmapData;
import org.apache.ibatis.annotations.Select;

public interface MindmapDataMapper extends BaseMapper<MindmapData> {

    @Select("SELECT * FROM mindmap_data WHERE resource_id = #{resourceId} LIMIT 1")
    MindmapData selectByResourceId(Long resourceId);
}
