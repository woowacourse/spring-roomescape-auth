package roomescape.domain;

import java.util.Optional;

public class Member {
    private final long id;
    private final Name name;
    private final Email email;
    private final Password password;
    private final MemberRole role;
    private final Store managedStore;

    private Member(long id, Name name, Email email, Password password, MemberRole role, Store managedStore) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.managedStore = managedStore;
    }

    public static Member of(long id, String name, String email, String password, String role, Store managedStore) {
        return new Member(id, Name.from(name), Email.from(email), Password.from(password),
                MemberRole.from(role), managedStore);
    }

    public static Member of(long id, String name, String email, String password, String role) {
        return of(id, name, email, password, role, null);
    }

    public static Member of(String name, String email, String password) {
        return new Member(0L, Name.from(name), Email.from(email), Password.from(password),
                MemberRole.USER, null);
    }

    public boolean matchesPassword(String rawPassword) {
        return password.matches(rawPassword);
    }

    public boolean canManage(Reservation reservation) {
        if (role == MemberRole.ADMIN) {
            return true;
        }
        if (role == MemberRole.MANAGER) {
            return managedStore != null
                    && managedStore.getId() == reservation.getTheme().getStore().getId();
        }
        return reservation.getMember().getId() == this.id;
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

    public Optional<Store> getManagedStore() {
        return Optional.ofNullable(managedStore);
    }
}
