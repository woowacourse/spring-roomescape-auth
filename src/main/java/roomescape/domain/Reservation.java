package roomescape.domain;

public class Reservation {
    private final long id;
    private final Member member;
    private final ReservationDate date;
    private final ReservationTime time;
    private final Theme theme;

    private Reservation(long id, Member member, ReservationDate date, ReservationTime time, Theme theme) {
        this.id = id;
        this.member = member;
        this.date = date;
        this.time = time;
        this.theme = theme;
    }

    public static Reservation of(long id, Member member, String date, ReservationTime time, Theme theme) {
        return new Reservation(id, member, ReservationDate.from(date), time, theme);
    }

    public static Reservation of(long id, Member member, ReservationDate date, ReservationTime time, Theme theme) {
        return new Reservation(id, member, date, time, theme);
    }

    public static Reservation of(Member member, String date, ReservationTime time, Theme theme) {
        return new Reservation(0L, member, ReservationDate.from(date), time, theme);
    }

    public long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public String getName() {
        return member.getName();
    }

    public ReservationDate getDate() {
        return date;
    }

    public ReservationTime getTime() {
        return time;
    }

    public Theme getTheme() {
        return theme;
    }
}
