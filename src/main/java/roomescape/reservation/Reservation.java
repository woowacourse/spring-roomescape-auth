package roomescape.reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import roomescape.exception.ErrorReason;
import roomescape.exception.RoomescapeException;
import roomescape.member.Member;
import roomescape.theme.Theme;
import roomescape.time.ReservationTime;

public class Reservation {

    private final Long id;
    private final Member member;
    private final Theme theme;
    private final LocalDate date;
    private final ReservationTime time;
    private final LocalDateTime deletedAt;

    public Reservation(Long id, Member member, Theme theme, LocalDate date, ReservationTime time,
                       LocalDateTime deletedAt) {
        this.id = id;
        this.member = member;
        this.theme = theme;
        this.date = date;
        this.time = time;
        this.deletedAt = deletedAt;
    }

    public Reservation(Member member, Theme theme, LocalDate date, ReservationTime time, LocalDateTime now) {
        validateNotPast(date, time, now);
        this.id = null;
        this.member = member;
        this.theme = theme;
        this.date = date;
        this.time = time;
        this.deletedAt = null;
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Theme getTheme() {
        return theme;
    }

    public LocalDate getDate() {
        return date;
    }

    public ReservationTime getTime() {
        return time;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public Reservation cancel(LocalDateTime now) {
        validateActiveReservation();
        validateNotPast(date, time, now);
        return new Reservation(this.id, this.member, this.theme, this.date, this.time, now);
    }

    public Reservation change(Theme newTheme, LocalDate newDate, ReservationTime newTime, LocalDateTime now) {
        validateActiveReservation();
        validateNotPast(newDate, newTime, now);
        return new Reservation(this.id, this.member, newTheme, newDate, newTime, null);
    }

    public void checkOwner(Member member) {
        if (member.isManager()) {
            return;
        }
        if (!belongsTo(member.getId())) {
            throw new RoomescapeException(ErrorReason.RESERVATION_NOT_OWNER);
        }
    }

    private boolean belongsTo(Long memberId) {
        return Objects.equals(this.member.getId(), memberId);
    }

    private void validateActiveReservation() {
        if (this.deletedAt != null) {
            throw new RoomescapeException(ErrorReason.RESERVATION_ALREADY_CANCELED);
        }
    }

    private void validateNotPast(LocalDate date, ReservationTime time, LocalDateTime now) {
        if (time.isPast(date, now)) {
            throw new RoomescapeException(ErrorReason.PAST_RESERVATION);
        }
    }
}
