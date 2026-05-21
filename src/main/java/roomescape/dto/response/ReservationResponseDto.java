package roomescape.dto.response;

import roomescape.dao.row.ReservationRow;
import roomescape.domain.Reservation;

import java.time.LocalDate;

public record ReservationResponseDto(
        Long id,
        String name,
        LocalDate date,
        ThemeResponseDto themeResponseDto,
        TimeResponseDto timeDto,
        StoreResponseDto storeDto
) {
    public static ReservationResponseDto from(ReservationRow row) {
        return new ReservationResponseDto(
                row.id(),
                row.name(),
                row.date(),
                ThemeResponseDto.from(row.themeRow()),
                TimeResponseDto.from(row.timeRow()),
                StoreResponseDto.from(row.storeRow())
        );
    }

    public static ReservationResponseDto from(Reservation reservation) {
        return new ReservationResponseDto(
                reservation.getId(),
                reservation.getName().value(),
                reservation.getDate(),
                ThemeResponseDto.from(reservation.getTheme()),
                TimeResponseDto.from(reservation.getTime()),
                StoreResponseDto.from(reservation.getStore())
        );
    }
}
