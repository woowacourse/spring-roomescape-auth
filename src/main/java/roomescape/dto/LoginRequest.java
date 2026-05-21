package roomescape.dto;

public record LoginRequest(
        String memberId,
        String password
) {
}
