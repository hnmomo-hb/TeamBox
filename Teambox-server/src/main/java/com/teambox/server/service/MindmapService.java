package com.teambox.server.service;

import com.teambox.server.entity.MindmapData;

public interface MindmapService {

    MindmapData getByResourceId(Long resourceId);

    MindmapData save(Long resourceId, Long userId, String mindJson);

    MindmapData generateFromDoc(Long resourceId, Long userId);
}
