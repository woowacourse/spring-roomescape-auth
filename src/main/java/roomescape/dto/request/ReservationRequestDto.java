package roomescape.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record ReservationRequestDto(
        @NotNull LocalDate date,
        @NotNull @Positive Long timeId,
        @NotNull @Positive Long themeId,
        @NotNull @Positive Long storeId
) {
}
