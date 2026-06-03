package com.teambox.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teambox.server.entity.SheetSnapshot;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SheetSnapshotMapper extends BaseMapper<SheetSnapshot> {

    @Select("SELECT * FROM sheet_snapshot WHERE resource_id = #{resourceId} ORDER BY version_number DESC LIMIT 1")
    SheetSnapshot selectLatestByResourceId(Long resourceId);

    @Select("SELECT * FROM sheet_snapshot WHERE resource_id = #{resourceId} ORDER BY version_number DESC")
    List<SheetSnapshot> selectVersionsByResourceId(Long resourceId);
}
