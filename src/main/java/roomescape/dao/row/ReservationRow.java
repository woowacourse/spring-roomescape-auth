package roomescape.dao.row;

import roomescape.domain.Reservation;
import roomescape.domain.vo.Name;

import java.time.LocalDate;

public record ReservationRow(
        Long id,
        String name,
        LocalDate date,
        TimeRow timeRow,
        ThemeRow themeRow,
        StoreRow storeRow
) implements DomainConvertible<Reservation> {

    public ReservationRow(String name, LocalDate date, TimeRow time, ThemeRow theme, StoreRow store) {
        this(null, name, date, time, theme, store);
    }

    public static ReservationRow from(Reservation reservation) {
        return new ReservationRow(
                reservation.getId(),
                reservation.getName().value(),
                reservation.getDate(),
                TimeRow.from(reservation.getTime()),
                ThemeRow.from(reservation.getTheme()),
                StoreRow.from(reservation.getStore())
        );
    }

    @Override
    public Reservation toDomain() {
        return Reservation.restore(id, new Name(name), date, timeRow.toDomain(), themeRow.toDomain(), storeRow.toDomain());
    }
}
