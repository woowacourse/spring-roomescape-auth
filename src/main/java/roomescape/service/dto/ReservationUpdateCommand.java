package roomescape.service.dto;

import java.time.LocalDate;

public record ReservationUpdateCommand(
        Long id,
        Long memberId,
        LocalDate date,
        Long timeId
) {
}