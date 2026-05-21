package roomescape.theme.domain;

import roomescape.store.domain.Store;

public class Theme {

    private Long id;
    private String name;
    private String description;
    private String thumbnail;
    private Store store;

    public Theme(Long id, String name, String description, String thumbnail, Store store) {
        validateName(name);
        validateDescription(description);
        validateThumbnail(thumbnail);
        validateStore(store);
        this.id = id;
        this.name = name;
        this.description = description;
        this.thumbnail = thumbnail;
        this.store = store;
    }

    private void validateStore(Store store) {
        if (store == null) {
            throw new IllegalArgumentException("테마가 속한 매장은 비어있을 수 없습니다.");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("테마 이름은 비어있을 수 없습니다.");
        }
    }

    private void validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("테마 설명은 비어있을 수 없습니다.");
        }
    }

    private void validateThumbnail(String thumbnail) {
        if (thumbnail == null || thumbnail.isBlank()) {
            throw new IllegalArgumentException("테마 썸네일은 비어있을 수 없습니다.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public Store getStore() {
        return store;
    }

    public Long getStoreId() {
        return store.getId();
    }
}
