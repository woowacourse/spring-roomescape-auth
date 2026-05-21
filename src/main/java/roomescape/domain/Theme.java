package roomescape.domain;

public class Theme {
    private final long id;
    private final Store store;
    private final String name;
    private final String description;
    private final String thumbnailUrl;

    private Theme(long id, Store store, String name, String description, String thumbnailUrl) {
        this.id = id;
        this.store = store;
        this.name = name;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
    }

    public static Theme of(long id, Store store, String name, String description, String thumbnailUrl) {
        return new Theme(id, store, name, description, thumbnailUrl);
    }

    public static Theme of(Store store, String name, String description, String thumbnailUrl) {
        return new Theme(0L, store, name, description, thumbnailUrl);
    }

    public long getId() {
        return id;
    }

    public Store getStore() {
        return store;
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
}
