package roomescape.reservation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservationCreateRequest(
        @NotNull(message = "예약 날짜는 필수입니다.")
        LocalDate date,

        @NotNull(message = "예약할 시간은 필수입니다.")
        Long timeId,

        @NotNull(message = "예약할 테마는 필수입니다.")
        Long themeId
) {
}
