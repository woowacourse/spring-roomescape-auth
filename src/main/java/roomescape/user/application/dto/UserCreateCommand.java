package roomescape.user.application.dto;

import roomescape.user.domain.User;

public record UserCreateCommand(
        String username,
        String password
){
    public User toEntity() {
        return User.builder()
                .username(username)
                .password(password)
                .build();
    }
}
