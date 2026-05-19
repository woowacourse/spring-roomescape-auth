package roomescape.domain;

public enum MemberRole {
    USER,
    ADMIN;

    public static MemberRole from(String value) {
        if (value == null) {
            return USER;
        }
        return MemberRole.valueOf(value.toUpperCase());
    }
}
