package roomescape.domain;

public class User {
    private Long id;
    private String username;
    private Password password;
    private String name;
    private Role role;

    public User(Long id, String username, Password password, String name, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Password getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public String getRoleName() {
        return role.name();
    }
}
