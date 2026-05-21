package roomescape.controller.dto;

import roomescape.domain.Member;

public class LoginMemberResponse {
    private final long id;
    private final String name;
    private final String email;
    private final String role;

    public LoginMemberResponse(long id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public static LoginMemberResponse from(Member member) {
        return new LoginMemberResponse(member.getId(), member.getName(),
                member.getEmail(), member.getRole().name());
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}
