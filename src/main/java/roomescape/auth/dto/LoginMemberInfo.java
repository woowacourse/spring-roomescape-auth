package roomescape.auth.dto;

import io.jsonwebtoken.Claims;
import roomescape.member.domain.Role;

public record LoginMemberInfo(Long id, String name, String email, Role role) {
    public static LoginMemberInfo from(Claims claims) {
        return new LoginMemberInfo(
                Long.valueOf(claims.getSubject()),
                claims.get("name", String.class),
                claims.get("email", String.class),
                Role.valueOf(claims.get("role", String.class))
        );
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }
}
