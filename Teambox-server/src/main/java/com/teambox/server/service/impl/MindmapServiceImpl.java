package com.teambox.server.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.*;
import com.teambox.server.mapper.*;
import com.teambox.server.service.MindmapService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MindmapServiceImpl implements MindmapService {

    private final MindmapDataMapper mindmapMapper;
    private final DocContentMapper docContentMapper;
    private final ResourceMapper resourceMapper;
    private final SpaceMemberMapper spaceMemberMapper;
    private final CurrentUserUtil currentUserUtil;

    public MindmapServiceImpl(MindmapDataMapper mindmapMapper, DocContentMapper docContentMapper,
                              ResourceMapper resourceMapper, SpaceMemberMapper spaceMemberMapper,
                              CurrentUserUtil currentUserUtil) {
        this.mindmapMapper = mindmapMapper;
        this.docContentMapper = docContentMapper;
        this.resourceMapper = resourceMapper;
        this.spaceMemberMapper = spaceMemberMapper;
        this.currentUserUtil = currentUserUtil;
    }

    @Override
    public MindmapData getByResourceId(Long resourceId) {
        checkAccess(resourceId);
        return mindmapMapper.selectByResourceId(resourceId);
    }

    @Override
    public MindmapData save(Long resourceId, Long userId, String mindJson) {
        checkAccess(resourceId);
        MindmapData data = mindmapMapper.selectByResourceId(resourceId);
        if (data == null) {
            data = new MindmapData();
            data.setResourceId(resourceId);
            data.setCreatorId(userId);
            data.setCreateTime(LocalDateTime.now());
        }
        data.setMindJson(mindJson);
        data.setUpdateTime(LocalDateTime.now());
        if (data.getId() != null) {
            mindmapMapper.updateById(data);
        } else {
            mindmapMapper.insert(data);
        }
        return data;
    }

    @Override
    public MindmapData generateFromDoc(Long resourceId, Long userId) {
        checkAccess(resourceId);
        // Read the mindmap resource (which is in the same space)
        Resource mindmapRes = resourceMapper.selectById(resourceId);
        if (mindmapRes == null) throw new RuntimeException("资源不存在");

        // Find a DOC resource in the same space to generate from
        LambdaQueryWrapper<Resource> rw = new LambdaQueryWrapper<>();
        rw.eq(Resource::getSpaceId, mindmapRes.getSpaceId()).eq(Resource::getType, "DOC");
        List<Resource> docs = resourceMapper.selectList(rw);

        // Use the first doc with content as source
        String rootTopic = "新思维导图";
        List<Map<String, Object>> children = new ArrayList<>();

        for (Resource doc : docs) {
            DocContent latest = docContentMapper.selectLatestByResourceId(doc.getId());
            if (latest == null || latest.getContentJson() == null) continue;

            rootTopic = doc.getName();
            children = parseDocToNodes(latest.getContentJson());
            break;
        }

        Map<String, Object> tree = buildNodeTree("root", rootTopic, children);
        String mindJson = JSON.toJSONString(tree);
        return save(resourceId, userId, mindJson);
    }

    private List<Map<String, Object>> parseDocToNodes(String contentJson) {
        List<Map<String, Object>> nodes = new ArrayList<>();
        try {
            JSONObject doc = JSON.parseObject(contentJson);
            JSONArray content = doc.getJSONArray("content");
            if (content == null) return nodes;

            Stack<Map<String, Object>> stack = new Stack<>();
            int idCounter = 0;

            for (int i = 0; i < content.size(); i++) {
                JSONObject node = content.getJSONObject(i);
                if (!"heading".equals(node.getString("type"))) continue;

                JSONObject attrs = node.getJSONObject("attrs");
                int level = attrs != null ? attrs.getIntValue("level", 1) : 1;

                // Get heading text
                JSONArray textContent = node.getJSONArray("content");
                StringBuilder text = new StringBuilder();
                if (textContent != null) {
                    for (int j = 0; j < textContent.size(); j++) {
                        JSONObject tc = textContent.getJSONObject(j);
                        if ("text".equals(tc.getString("type"))) {
                            text.append(tc.getString("text"));
                        }
                    }
                }

                Map<String, Object> childNode = buildNodeTree("n" + (++idCounter), text.toString(), new ArrayList<>());

                // Pop stack to find the right parent
                while (!stack.isEmpty()) {
                    Map<String, Object> peek = stack.peek();
                    Integer peekLevel = (Integer) peek.get("_level");
                    if (peekLevel != null && peekLevel < level) break;
                    stack.pop();
                }

                childNode.put("_level", level);

                if (stack.isEmpty()) {
                    nodes.add(childNode);
                } else {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> parentChildren = (List<Map<String, Object>>) stack.peek().get("children");
                    parentChildren.add(childNode);
                }
                stack.push(childNode);
            }
        } catch (Exception ignored) {}
        return nodes;
    }

    private Map<String, Object> buildNodeTree(String id, String topic, List<Map<String, Object>> children) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("id", id);
        node.put("topic", topic);
        List<Map<String, Object>> cleanChildren = new ArrayList<>();
        for (Map<String, Object> child : children) {
            Map<String, Object> cleaned = new LinkedHashMap<>(child);
            cleaned.remove("_level");
            cleanChildren.add(cleaned);
        }
        node.put("children", cleanChildren);
        return node;
    }

    private void checkAccess(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) throw new RuntimeException("资源不存在");
        Long userId = currentUserUtil.getCurrentUserId();
        LambdaQueryWrapper<SpaceMember> w = new LambdaQueryWrapper<>();
        w.eq(SpaceMember::getSpaceId, resource.getSpaceId()).eq(SpaceMember::getUserId, userId);
        if (spaceMemberMapper.selectCount(w) == 0) throw new RuntimeException("无权访问");
    }
}
