package roomescape.controller.dto;

import roomescape.domain.Member;

public class LoginResponse {
    private final String accessToken;
    private final long id;
    private final String name;
    private final String email;
    private final String role;

    public LoginResponse(String accessToken, long id, String name, String email, String role) {
        this.accessToken = accessToken;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public static LoginResponse of(String accessToken, Member member) {
        return new LoginResponse(accessToken, member.getId(), member.getName(),
                member.getEmail(), member.getRole().name());
    }

    public String getAccessToken() {
        return accessToken;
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
