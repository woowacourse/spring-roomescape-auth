package roomescape.reservation.domain;

import org.junit.jupiter.api.Test;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.store.domain.Store;
import roomescape.theme.domain.Theme;
import roomescape.time.domain.ReservationTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.*;

class ReservationTest {

    private static final Store GANGNAM = new Store(1L, "강남점");
    private static final Store HONGDAE = new Store(2L, "홍대점");

    private Theme gangnamTheme() {
        return new Theme(1L, "공포방", "무서운방입니다.", "image-url", GANGNAM);
    }

    private Member normal(Long id) {
        return new Member(id, "어셔", "email" + id, "password", Role.NORMAL, null);
    }

    @Test
    void 유효한_값으로_예약을_생성하면_필드가_저장된다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Member member = normal(1L);
        Reservation reservation = new Reservation(1L, member, LocalDate.of(2026, 5, 1), time, theme);

        assertThat(reservation.getMember()).isEqualTo(member);
        assertThat(reservation.getDate()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(reservation.getTime()).isEqualTo(time);
    }

    @Test
    void 예약자가_null이면_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();

        assertThatThrownBy(() -> new Reservation(1L, null, LocalDate.of(2026, 5, 1), time, theme))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("예약자는 비어있을 수 없습니다.");
    }

    @Test
    void 예약_날짜가_null이면_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();

        assertThatThrownBy(() -> new Reservation(1L, normal(1L), null, time, theme))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("예약 날짜는 비어있을 수 없습니다.");
    }

    @Test
    void 예약_시간이_null이면_예외가_발생한다() {
        Theme theme = gangnamTheme();

        assertThatThrownBy(() -> new Reservation(1L, normal(1L), LocalDate.of(2026, 5, 1), null, theme))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("예약 시간은 비어있을 수 없습니다.");
    }

    @Test
    void 예약_테마가_null이면_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));

        assertThatThrownBy(() -> new Reservation(1L, normal(1L), LocalDate.of(2026, 5, 1), time, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("예약 테마는 비어있을 수 없습니다.");
    }

    @Test
    void 예약자_ID가_같으면_정상통과한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.now(), time, theme);

        assertThatCode(() -> reservation.validateOwnedBy(1L))
                .doesNotThrowAnyException();
    }

    @Test
    void 예약자_ID가_다르면_RESERVATION_FORBIDDEN_예외를_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.now(), time, theme);

        assertThatThrownBy(() -> reservation.validateOwnedBy(2L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_FORBIDDEN);
    }

    @Test
    void 예약_시점이_주어진_시간보다_과거이면_예외를_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.of(2020, 1, 1), time, theme);

        assertThatThrownBy(() -> reservation.validateNotExpired(LocalDateTime.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_EXPIRED);
    }

    @Test
    void 예약_시점이_주어진_시각보다_미래이면_정상_통과한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.of(2099, 12, 31), time, theme);

        assertThatCode(() -> reservation.validateNotExpired(LocalDateTime.of(2026, 5, 13, 14, 0)))
                .doesNotThrowAnyException();
    }

    @Test
    void 매니저의_매장과_예약의_매장이_일치하면_정상_통과한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.now(), time, theme);

        assertThatCode(() -> reservation.validateManagedBy(GANGNAM.getId()))
                .doesNotThrowAnyException();
    }

    @Test
    void 매니저의_매장과_예약의_매장이_다르면_FORBIDDEN_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.now(), time, theme);

        assertThatThrownBy(() -> reservation.validateManagedBy(HONGDAE.getId()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);
    }

    @Test
    void 매니저_매장이_null이면_FORBIDDEN_예외가_발생한다() {
        ReservationTime time = new ReservationTime(1L, LocalTime.of(10, 0));
        Theme theme = gangnamTheme();
        Reservation reservation = new Reservation(1L, normal(1L), LocalDate.now(), time, theme);

        assertThatThrownBy(() -> reservation.validateManagedBy(null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);
    }
}
