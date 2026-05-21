package roomescape.domain;

import roomescape.domain.exception.DomainReason;
import roomescape.domain.exception.DomainRuleViolationException;
import roomescape.domain.vo.Name;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservation {
    private final Long id;
    private final Name name;
    private final LocalDate date;
    private final Time time;
    private final Theme theme;
    private final Store store;

    private Reservation(Long id, Name name, LocalDate date, Time time, Theme theme, Store store) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.time = time;
        this.theme = theme;
        this.store = store;
    }

    public static Reservation create(Name name, LocalDate date, Time time, Theme theme, Store store, LocalDateTime now) {
        Reservation reservation = new Reservation(null, name, date, time, theme, store);
        reservation.validate(now);
        return reservation;
    }

    public static Reservation restore(Long id, Name name, LocalDate date, Time time, Theme theme, Store store) {
        return new Reservation(id, name, date, time, theme, store);
    }

    public Reservation update(Name name, LocalDate date, Time time, Theme theme, Store store, LocalDateTime now) {
        Reservation updated = new Reservation(this.id, name, date, time, theme, store);
        updated.validate(now);
        return updated;
    }

    private void validate(LocalDateTime now) {
        if (isPast(now)) {
            throw new DomainRuleViolationException(DomainReason.RESERVATION_PAST_DATE);
        }

        LocalDate maxAvailableDate = now.toLocalDate().plusDays(14);
        if (this.date.isAfter(maxAvailableDate)) {
            throw new DomainRuleViolationException(DomainReason.RESERVATION_OVER_MAX_PERIOD);
        }
    }

    public boolean isDeletable(LocalDateTime now) {
        return !isPast(now);
    }

    private boolean isPast(LocalDateTime now) {
        return LocalDateTime.of(this.date, this.time.getStartAt()).isBefore(now);
    }

    public Long getId() { return id; }
    public Name getName() { return name; }
    public LocalDate getDate() { return date; }
    public Time getTime() { return time; }
    public Theme getTheme() { return theme; }
    public Store getStore() { return store; }
}
