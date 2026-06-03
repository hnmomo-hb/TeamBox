package com.teambox.server.dto;

import lombok.Data;
import java.util.List;

@Data
public class WorkbenchResponse {
    private List<RecentItem> recentResources;
    private List<SpaceItem> mySpaces;
    private List<FavoriteItem> favoriteResources;
    private List<NotifItem> notifications;

    @Data
    public static class RecentItem {
        private Long id;
        private String name;
        private String type;
        private Long spaceId;
        private String spaceName;
        private String updateTime;
    }

    @Data
    public static class SpaceItem {
        private Long id;
        private String name;
        private String icon;
        private Integer memberCount;
    }

    @Data
    public static class FavoriteItem {
        private Long id;
        private String name;
        private String type;
        private Long spaceId;
        private String spaceName;
    }

    @Data
    public static class NotifItem {
        private Long id;
        private String type;
        private String content;
        private Long resourceId;
        private Integer isRead;
        private String createTime;
    }
}
