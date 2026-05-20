package roomescape.member.dto;

import jakarta.validation.constraints.NotBlank;

public record MemberSignUpRequest(
        @NotBlank String email,
        @NotBlank String password,
        @NotBlank String name
) {
}
