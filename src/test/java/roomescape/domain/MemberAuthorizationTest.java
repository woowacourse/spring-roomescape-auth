package roomescape.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MemberAuthorizationTest {

    private static final Store GANGNAM = Store.of(2L, "강남점");
    private static final Store HONGDAE = Store.of(3L, "홍대점");
    private static final ReservationTime TIME = ReservationTime.of(1L, "10:00");

    @Test
    void ADMIN은_모든_예약을_관리할_수_있다() {
        Member admin = Member.of(1L, "어드민", "admin@x.com", "admin123", "ADMIN");
        Reservation reservation = sampleReservation(99L, otherUser(), gangnamTheme());

        assertThat(admin.canManage(reservation)).isTrue();
    }

    @Test
    void MANAGER는_자기_매장_예약만_관리할_수_있다() {
        Member gangnamManager = Member.of(4L, "강남매니저", "gn@x.com", "gn123", "MANAGER", GANGNAM);
        Reservation own = sampleReservation(10L, otherUser(), gangnamTheme());
        Reservation other = sampleReservation(11L, otherUser(), hongdaeTheme());

        assertThat(gangnamManager.canManage(own)).isTrue();
        assertThat(gangnamManager.canManage(other)).isFalse();
    }

    @Test
    void 매니저_매장_정보가_없으면_관리할_수_없다() {
        Member manager = Member.of(4L, "매니저", "m@x.com", "m12345", "MANAGER", null);
        Reservation reservation = sampleReservation(10L, otherUser(), gangnamTheme());

        assertThat(manager.canManage(reservation)).isFalse();
    }

    @Test
    void USER는_본인_예약만_관리할_수_있다() {
        Member user = Member.of(2L, "아이큐", "iq@x.com", "iqpass", "USER");
        Reservation own = sampleReservation(10L, user, gangnamTheme());
        Reservation other = sampleReservation(11L, otherUser(), gangnamTheme());

        assertThat(user.canManage(own)).isTrue();
        assertThat(user.canManage(other)).isFalse();
    }

    private Member otherUser() {
        return Member.of(99L, "다른사용자", "x@x.com", "xxxxx", "USER");
    }

    private Theme gangnamTheme() {
        return Theme.of(1L, GANGNAM, "강남공포", "desc", "url");
    }

    private Theme hongdaeTheme() {
        return Theme.of(2L, HONGDAE, "홍대추리", "desc", "url");
    }

    private Reservation sampleReservation(long id, Member owner, Theme theme) {
        return Reservation.of(id, owner, "2099-01-01", TIME, theme);
    }
}
