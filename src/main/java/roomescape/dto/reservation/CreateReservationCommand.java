package roomescape.dto.reservation;

import java.time.LocalDate;

public record CreateReservationCommand(
        Long userId,
        Long themeId,
        LocalDate date,
        Long timeId
) {
    public static CreateReservationCommand of(Long userId, CreateReservationRequest request) {
        return new CreateReservationCommand(userId, request.themeId(), request.date(), request.timeId());
    }
}
