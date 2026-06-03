package com.teambox.server.controller;

import com.teambox.server.common.Result;
import com.teambox.server.service.FavoriteService;
import com.teambox.server.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final CurrentUserUtil currentUserUtil;

    public FavoriteController(FavoriteService favoriteService, CurrentUserUtil currentUserUtil) {
        this.favoriteService = favoriteService; this.currentUserUtil = currentUserUtil;
    }

    @PostMapping("/{resourceId}")
    public Result<String> add(@PathVariable Long resourceId) {
        favoriteService.addFavorite(currentUserUtil.getCurrentUserId(), resourceId);
        return Result.success("ok");
    }

    @DeleteMapping("/{resourceId}")
    public Result<String> remove(@PathVariable Long resourceId) {
        favoriteService.removeFavorite(currentUserUtil.getCurrentUserId(), resourceId);
        return Result.success("ok");
    }

    @GetMapping
    public Result<List<Map<String,Object>>> myFavorites() {
        return Result.success(favoriteService.getMyFavorites(currentUserUtil.getCurrentUserId()));
    }

    @GetMapping("/{resourceId}/status")
    public Result<Map<String,Boolean>> status(@PathVariable Long resourceId) {
        boolean fav = favoriteService.isFavorited(currentUserUtil.getCurrentUserId(), resourceId);
        return Result.success(Map.of("isFavorited", fav));
    }
}
