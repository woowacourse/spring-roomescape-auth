package roomescape.domain;

import java.util.Objects;

public class Store {
    private final long id;
    private final String name;

    private Store(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public static Store of(long id, String name) {
        return new Store(id, name);
    }

    public static Store of(String name) {
        return new Store(0L, name);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Store store = (Store) o;
        return id == store.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
