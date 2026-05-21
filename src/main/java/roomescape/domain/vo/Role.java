package roomescape.domain.vo;

import java.util.Arrays;

public enum Role {
    ADMIN("admin"),
    MANAGER("manager"),
    USER("user");

    private String name;

    Role(String name) {
        this.name = name;
    }

    public static Role of(String role) {
        return Arrays.stream(values())
                .filter(value -> value.name.equals(role))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 역할입니다: " + role));
    }

    public boolean isAdmin() {
        return this == Role.ADMIN;
    }

    public boolean isManager() {
        return this == Role.MANAGER;
    }

    public String getName() {
        return name;
    }
}
