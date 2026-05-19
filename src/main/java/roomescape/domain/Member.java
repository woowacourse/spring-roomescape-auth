package roomescape.domain;

public class Member {
    private final long id;
    private final Name name;
    private final Email email;
    private final Password password;
    private final MemberRole role;

    private Member(long id, Name name, Email email, Password password, MemberRole role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public static Member of(long id, String name, String email, String password, String role) {
        return new Member(id, Name.from(name), Email.from(email), Password.from(password), MemberRole.from(role));
    }

    public static Member of(String name, String email, String password) {
        return new Member(0L, Name.from(name), Email.from(email), Password.from(password), MemberRole.USER);
    }

    public boolean matchesPassword(String rawPassword) {
        return password.matches(rawPassword);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name.getValue();
    }

    public String getEmail() {
        return email.getValue();
    }

    public String getPassword() {
        return password.getValue();
    }

    public MemberRole getRole() {
        return role;
    }
}
