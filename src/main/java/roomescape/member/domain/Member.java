package roomescape.member.domain;

public class Member {
    private final Long id;
    private final String email;
    private final String password;
    private final String name;
    private final Role role;
    private final Long storeId;

    public Member(Long id, String name, String email, String password, Role role, Long storeId) {
        validateName(name);
        validateEmail(email);
        validatePassword(password);
        validateRole(role);
        validateManagerStore(role, storeId);
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.storeId = storeId;
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일은 비어있을 수 없습니다.");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("비밀번호는 비어있을 수 없습니다.");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어있을 수 없습니다.");
        }
    }

    private void validateRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("회원 권한은 비어있을 수 없습니다.");
        }
    }

    private void validateManagerStore(Role role, Long storeId) {
        if (role == Role.ADMIN && storeId == null) {
            throw new IllegalArgumentException("매니저는 소속 매장이 있어야 합니다.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public Long getStoreId() {
        return storeId;
    }

    public boolean isMatch(String password) {
        return password.equals(this.password);
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    public boolean isManagerOf(Long storeId) {
        return isAdmin() && this.storeId != null && this.storeId.equals(storeId);
    }
}
