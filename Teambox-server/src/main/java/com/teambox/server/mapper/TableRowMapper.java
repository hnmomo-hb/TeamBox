package com.teambox.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teambox.server.entity.TableRow;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TableRowMapper extends BaseMapper<TableRow> {

    @Select("SELECT * FROM table_row WHERE resource_id = #{resourceId} ORDER BY sort_order ASC")
    List<TableRow> selectByResourceIdOrderBySort(Long resourceId);
}
