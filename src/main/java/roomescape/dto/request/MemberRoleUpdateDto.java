package roomescape.dto.request;

import jakarta.validation.constraints.NotBlank;

public record MemberRoleUpdateDto(
        @NotBlank String role
) {
}
