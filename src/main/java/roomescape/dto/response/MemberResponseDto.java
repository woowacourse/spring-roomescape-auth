package roomescape.dto.response;

import roomescape.dao.row.MemberRow;

public record MemberResponseDto(Long id, String name) {
    public static MemberResponseDto from(MemberRow row) {
        return new MemberResponseDto(row.id(), row.name());
    }
}
