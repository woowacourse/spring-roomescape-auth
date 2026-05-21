package roomescape.domain;

public enum MemberRole {
    USER,
    MANAGER,
    ADMIN;

    public static MemberRole from(String value) {
        if (value == null) {
            return USER;
        }
        return MemberRole.valueOf(value.toUpperCase());
    }
}
