package roomescape.dto.reservation;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateReservationRequest(
        @NotNull Long userId,
        @NotNull Long themeId,
        @NotNull LocalDate date,
        @NotNull Long timeId
) {
}
