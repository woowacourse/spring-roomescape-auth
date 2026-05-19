package roomescape.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import roomescape.domain.exception.DomainValidationException;

class ReservationTest {

    private static final Member VALID_MEMBER = new Member(1L, "브라운", "brown@roomescape.com", "password");
    private static final ReservationTime VALID_TIME = new ReservationTime(1L, LocalTime.of(10, 0));
    private static final LocalDate VALID_DATE = LocalDate.of(2026, 1, 1);
    private static final Theme VALID_THEME = new Theme(
            1L,
            "무인도 탈출",
            "갯벌이 많은 무인도를 탈출하는 흥미진진 대탈출!",
            "https://picsum.photos/seed/roomescape1/800/600.jpg"
    );

    @Test
    @DisplayName("예약자,날짜,시간,테마가 모두 유효하면 예약을 생성한다")
    void create() {
        assertDoesNotThrow(() -> new Reservation(1L, VALID_MEMBER, VALID_DATE, VALID_TIME, VALID_THEME));
    }

    @Test
    @DisplayName("id가 null이어도 예약을 생성할 수 있다")
    void create_nullId() {
        assertDoesNotThrow(() -> new Reservation(null, VALID_MEMBER, VALID_DATE, VALID_TIME, VALID_THEME));
    }

    @Test
    @DisplayName("예약자가 null이면 예외가 발생한다")
    void create_nullMember() {
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> new Reservation(1L, null, VALID_DATE, VALID_TIME, VALID_THEME)
        );
        assertEquals("예약자는 비어 있을 수 없습니다.", exception.getMessage());
    }

    @Test
    @DisplayName("날짜가 null이면 예외가 발생한다")
    void create_nullDate() {
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> new Reservation(1L, VALID_MEMBER, null, VALID_TIME, VALID_THEME)
        );
        assertEquals("예약 날짜는 비어 있을 수 없습니다.", exception.getMessage());
    }

    @Test
    @DisplayName("시간이 null이면 예외가 발생한다")
    void create_nullTime() {
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> new Reservation(1L, VALID_MEMBER, VALID_DATE, null, VALID_THEME)
        );
        assertEquals("예약 시간은 비어 있을 수 없습니다.", exception.getMessage());
    }

    @Test
    @DisplayName("테마가 null이면 예외가 발생한다")
    void create_nullTheme() {
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> new Reservation(1L, VALID_MEMBER, VALID_DATE, VALID_TIME, null)
        );
        assertEquals("예약 테마는 비어 있을 수 없습니다.", exception.getMessage());
    }
}