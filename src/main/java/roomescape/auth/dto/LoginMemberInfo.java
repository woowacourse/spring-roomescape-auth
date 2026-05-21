package roomescape.auth.dto;

import io.jsonwebtoken.Claims;
import roomescape.member.domain.Role;

public record LoginMemberInfo(Long id, String name, String email, Role role, Long storeId) {
    public static LoginMemberInfo from(Claims claims) {
        Number rawStoreId = claims.get("storeId", Number.class);
        Long storeId = (rawStoreId == null) ? null : rawStoreId.longValue();
        return new LoginMemberInfo(
                Long.valueOf(claims.getSubject()),
                claims.get("name", String.class),
                claims.get("email", String.class),
                Role.valueOf(claims.get("role", String.class)),
                storeId
        );
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    public boolean isManager() {
        return isAdmin() && storeId != null;
    }

    public boolean isManagerOf(Long storeId) {
        return isManager() && this.storeId.equals(storeId);
    }
}
