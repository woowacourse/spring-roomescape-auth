package roomescape.service.dto;

import java.time.LocalDate;

public record ReservationCreateCommand(
        Long memberId,
        LocalDate date,
        Long timeId,
        Long themeId
) {
}