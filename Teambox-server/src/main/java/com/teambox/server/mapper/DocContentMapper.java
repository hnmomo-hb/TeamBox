package com.teambox.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.teambox.server.entity.DocContent;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DocContentMapper extends BaseMapper<DocContent> {

    @Select("SELECT * FROM doc_content WHERE resource_id = #{resourceId} ORDER BY version_number DESC LIMIT 1")
    DocContent selectLatestByResourceId(Long resourceId);

    @Select("SELECT * FROM doc_content WHERE resource_id = #{resourceId} ORDER BY version_number DESC")
    List<DocContent> selectVersionsByResourceId(Long resourceId);
}
