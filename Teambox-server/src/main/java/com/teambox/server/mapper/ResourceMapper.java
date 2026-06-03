package com.teambox.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teambox.server.entity.Resource;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ResourceMapper extends BaseMapper<Resource> {

    @Select("SELECT * FROM resource WHERE space_id = #{spaceId} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Resource> selectBySpaceId(Long spaceId);

    @Select("SELECT * FROM resource WHERE parent_id = #{parentId} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Resource> selectChildren(Long parentId);

    @Select("SELECT * FROM resource WHERE space_id = #{spaceId} AND is_deleted = 1 ORDER BY update_time DESC")
    List<Resource> selectRecycledBySpaceId(Long spaceId);

    @Select("SELECT * FROM resource WHERE id = #{id}")
    Resource selectByIdIgnoreLogic(Long id);

    @Delete("DELETE FROM resource WHERE id = #{id}")
    int permanentDelete(Long id);
}
