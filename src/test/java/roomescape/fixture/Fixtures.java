package roomescape.fixture;

import java.time.LocalDate;
import java.time.LocalTime;
import roomescape.domain.Password;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationTime;
import roomescape.domain.Role;
import roomescape.domain.Theme;
import roomescape.domain.User;
import roomescape.dto.reservation.CancelReservationCommand;
import roomescape.dto.reservation.CreateReservationCommand;
import roomescape.dto.reservation.UpdateReservationCommand;

public final class Fixtures {

    private Fixtures() {
    }

    public static User member(String name) {
        return new User(name + "@test.com", Password.ofHashed("hash"), name, Role.MEMBER);
    }

    public static User manager(String name) {
        return new User(name + "@test.com", Password.ofHashed("hash"), name, Role.MANAGER);
    }

    public static User memberWithId(long id, String name) {
        return member(name).withId(id);
    }

    public static Theme theme(String name) {
        return new Theme(null, name, "설명", "https://thumbnail.url");
    }

    public static ReservationTime time(int hour) {
        return new ReservationTime(null, LocalTime.of(hour, 0));
    }

    public static Reservation reservation(User user, Theme theme, LocalDate date, ReservationTime time) {
        return new Reservation(null, user, theme, date, time);
    }

    public static Reservation sampleReservation(long id) {
        User user = memberWithId(1L, "브라운");
        Theme theme = new Theme(1L, "공포", "무서움", "https://thumbnail.url");
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        return new Reservation(id, user, theme, LocalDate.of(2026, 5, 6), time);
    }

    public static CreateReservationCommand createCommand(long userId, long themeId, LocalDate date, long timeId) {
        return new CreateReservationCommand(userId, themeId, date, timeId);
    }

    public static UpdateReservationCommand updateCommand(
            long reservationId, long userId, long themeId, LocalDate date, long timeId) {
        return new UpdateReservationCommand(reservationId, userId, themeId, date, timeId);
    }

    public static CancelReservationCommand cancelCommand(long reservationId, long userId) {
        return new CancelReservationCommand(reservationId, userId);
    }
}
