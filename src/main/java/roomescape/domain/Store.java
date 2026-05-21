package roomescape.domain;

public class Store {
    private Long id;
    private String name;
    private Member manager;

    private Store(Long id, String name, Member manager) {
        this.id = id;
        this.name = name;
        this.manager = manager;
    }

    public static Store create(String name, Member manager) {
        return new Store(null, name, manager);
    }

    public static Store restore(Long id, String name, Member manager) {
        return new Store(id, name, manager);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Member getManager() {
        return manager;
    }
}
