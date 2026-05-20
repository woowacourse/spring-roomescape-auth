package roomescape.member.dto;

public record MemberResponse(
        Long id,
        String email,
        String name,
        String role
) {
}
