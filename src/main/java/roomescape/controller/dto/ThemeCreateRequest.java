package roomescape.controller.dto;

public class ThemeCreateRequest {
    private final String name;
    private final String description;
    private final String thumbnailUrl;
    private final Long storeId;

    public ThemeCreateRequest(String name, String description, String thumbnailUrl, Long storeId) {
        this.name = name;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.storeId = storeId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public Long getStoreId() {
        return storeId;
    }
}
