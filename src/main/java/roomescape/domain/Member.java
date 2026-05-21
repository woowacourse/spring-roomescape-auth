package roomescape.domain;

import roomescape.domain.exception.ForbiddenException;
import roomescape.domain.vo.Name;
import roomescape.domain.vo.Password;
import roomescape.domain.vo.Role;

public class Member {
    private Long id;
    private Name name;
    private Password password;
    private Role role;

    private Member(Long id, Name name, Password password, Role role) {
        this.id = id;
        this.name = name;
        this.password = password;

        this.role = role;
    }

    public static Member create(String name, String password) {
        return new Member(null, new Name(name), new Password(password), Role.USER);
    }

    public static Member restore(Long id, String name, String password, String role) {
        return new Member(id, new Name(name), new Password(password), Role.of(role));
    }

    public Long getId() {
        return id;
    }

    public Name getName() {
        return name;
    }

    public Password getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public void requireAdmin() {
        if (!role.isAdmin()) {
            throw new ForbiddenException();
        }
    }
}
