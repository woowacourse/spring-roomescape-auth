package roomescape.domain;

import java.util.Objects;

public class Branch {

    private final Long id;
    private final String name;

    private final Long ManagerMemberId;

    private Branch(Long id, String name, Long ManagerMemberId) {
        // field validate required
        this.id = id;
        this.name = name;
        this.ManagerMemberId = ManagerMemberId;
    }

    public static Branch create(Long id, String name, Long ManagerMemberId) {
        return new Branch(null, name, ManagerMemberId);
    }

    public static Branch of(Long id, String name, Long ManagerMemberId) {
        return new Branch(id, name, ManagerMemberId);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getManagerMemberId() {
        return ManagerMemberId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Branch branch = (Branch) o;
        return Objects.equals(id, branch.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
