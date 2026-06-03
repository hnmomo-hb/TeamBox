package com.teambox.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.teambox.server.entity.*;
import com.teambox.server.mapper.*;
import com.teambox.server.service.FavoriteService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteMapper favoriteMapper;
    private final ResourceMapper resourceMapper;
    private final SpaceMapper spaceMapper;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, ResourceMapper resourceMapper, SpaceMapper spaceMapper) {
        this.favoriteMapper = favoriteMapper; this.resourceMapper = resourceMapper; this.spaceMapper = spaceMapper;
    }

    @Override
    public void addFavorite(Long userId, Long resourceId) {
        if (isFavorited(userId, resourceId)) return;
        Favorite f = new Favorite();
        f.setUserId(userId); f.setResourceId(resourceId); f.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(f);
    }

    @Override
    public void removeFavorite(Long userId, Long resourceId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getUserId, userId).eq(Favorite::getResourceId, resourceId));
    }

    @Override
    public boolean isFavorited(Long userId, Long resourceId) {
        return favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getUserId, userId).eq(Favorite::getResourceId, resourceId)) > 0;
    }

    @Override
    public List<Map<String,Object>> getMyFavorites(Long userId) {
        List<Favorite> favs = favoriteMapper.selectList(
            new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
        List<Map<String,Object>> result = new ArrayList<>();
        for (Favorite f : favs) {
            Resource r = resourceMapper.selectById(f.getResourceId());
            if (r == null) continue;
            Space s = spaceMapper.selectById(r.getSpaceId());
            Map<String,Object> m = new HashMap<>();
            m.put("id", r.getId()); m.put("name", r.getName()); m.put("type", r.getType());
            m.put("spaceId", r.getSpaceId()); m.put("spaceName", s != null ? s.getName() : "");
            m.put("favoriteId", f.getId()); m.put("createTime", f.getCreateTime());
            result.add(m);
        }
        return result;
    }
}
