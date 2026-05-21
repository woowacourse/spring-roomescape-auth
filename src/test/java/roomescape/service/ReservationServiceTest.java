package roomescape.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import roomescape.common.exception.RestApiException;
import roomescape.dao.ReservationDao;
import roomescape.dao.StoreDao;
import roomescape.dao.ThemeDao;
import roomescape.dao.TimeDao;
import roomescape.dao.row.MemberRow;
import roomescape.dao.row.ReservationRow;
import roomescape.dao.row.StoreRow;
import roomescape.dao.row.ThemeRow;
import roomescape.dao.row.TimeRow;
import roomescape.domain.Member;
import roomescape.dto.request.ReservationRequestDto;
import roomescape.dto.request.ReservationUpdateDto;
import roomescape.dto.response.ReservationResponseDto;
import roomescape.fixture.FakeMemberDao;
import roomescape.fixture.FakeReservationDao;
import roomescape.fixture.FakeStoreDao;
import roomescape.fixture.FakeThemeDao;
import roomescape.fixture.FakeTimeDao;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static roomescape.fixture.FakeDatabase.clearAll;

class ReservationServiceTest {

    private final static Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-05-10T03:00:00Z"),
            ZoneId.of("Asia/Seoul")
    );
    private static final LocalDate TODAY = LocalDate.of(2026, 5, 10);
    private static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    private ReservationService reservationService;
    private ReservationDao reservationDao;
    private TimeDao timeDao;
    private ThemeDao themeDao;
    private StoreDao storeDao;
    private FakeMemberDao memberDao;

    @BeforeEach
    void setUp() {
        clearAll();
        reservationDao = new FakeReservationDao();
        timeDao = new FakeTimeDao();
        themeDao = new FakeThemeDao();
        storeDao = new FakeStoreDao();
        memberDao = new FakeMemberDao();
        reservationService = new ReservationService(
                reservationDao, timeDao, themeDao, storeDao, FIXED_CLOCK
        );
    }

    private TimeRow givenTime(int hour) {
        return timeDao.create(new TimeRow(LocalTime.of(hour, 0)));
    }

    private ThemeRow givenTheme(String name) {
        return themeDao.create(new ThemeRow(name, "https://test.com", "테스트용 설명입니다"));
    }

    private StoreRow givenStore(String name) {
        MemberRow manager = memberDao.create(MemberRow.from(Member.create(name + "_manager", "Manager1234!")));
        return storeDao.create(new StoreRow(null, name, manager));
    }

    private ReservationRequestDto requestOf(LocalDate date, Long timeId, Long themeId, Long storeId) {
        return new ReservationRequestDto(date, timeId, themeId, storeId);
    }

    private ReservationUpdateDto updateOf(LocalDate date, Long timeId, Long themeId, Long storeId) {
        return new ReservationUpdateDto(date, timeId, themeId, storeId);
    }

    @Test
    void 조회할_id가_존재하지_않으면_예외처리한다() {
        assertThatThrownBy(() -> reservationService.findById(NOT_EXISTS_ID))
                .isInstanceOf(RestApiException.class);
    }

    @Nested
    @DisplayName("예약을 생성할때: ")
    class Create {

        @Test
        void 정상_요청이면_예약이_생성된다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");

            ReservationResponseDto response = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThat(response.id()).isNotNull();
            assertThat(response.name()).isEqualTo("유저1");
            assertThat(response.storeDto().id()).isEqualTo(store.id());
        }

        @Test
        void 시간이_존재하지_않는다면_예외_처리한다() {
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");

            assertThatThrownBy(() -> reservationService.create("유저1",
                    requestOf(TODAY, NOT_EXISTS_ID, theme.id(), store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 테마가_존재하지_않는다면_예외_처리한다() {
            TimeRow time = givenTime(14);
            StoreRow store = givenStore("강남점");

            assertThatThrownBy(() -> reservationService.create("유저1",
                    requestOf(TODAY, time.id(), NOT_EXISTS_ID, store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 매장이_존재하지_않는다면_예외_처리한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");

            assertThatThrownBy(() -> reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), NOT_EXISTS_ID)))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 테마_날짜_시간_매장이_동일한_예약이면_예외를_반환한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            reservationService.create("유저1", requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.create("유저2",
                    requestOf(TODAY, time.id(), theme.id(), store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 같은_테마_시간_날짜라도_매장이_다르면_예약_가능() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store1 = givenStore("강남점");
            StoreRow store2 = givenStore("홍대점");
            reservationService.create("유저1", requestOf(TODAY, time.id(), theme.id(), store1.id()));

            assertThatCode(() -> reservationService.create("유저2",
                    requestOf(TODAY, time.id(), theme.id(), store2.id())))
                    .doesNotThrowAnyException();
        }

        @Test
        void 같은_날짜_같은_테마지만_시간이_다르면_예약_가능() {
            TimeRow time1 = givenTime(14);
            TimeRow time2 = givenTime(15);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            reservationService.create("유저1", requestOf(TODAY, time1.id(), theme.id(), store.id()));

            assertThatCode(() -> reservationService.create("유저1",
                    requestOf(TODAY, time2.id(), theme.id(), store.id())))
                    .doesNotThrowAnyException();
        }

        @Test
        void 같은_시간_같은_날짜지만_테마가_다르면_예약_가능() {
            TimeRow time = givenTime(14);
            ThemeRow theme1 = givenTheme("방탈출1");
            ThemeRow theme2 = givenTheme("방탈출2");
            StoreRow store = givenStore("강남점");
            reservationService.create("유저1", requestOf(TODAY, time.id(), theme1.id(), store.id()));

            assertThatCode(() -> reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme2.id(), store.id())))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("예약을 삭제할 때: ")
    class DeleteById {

        @Test
        void 정상_요청이면_삭제된다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            reservationService.delete(created.id());

            assertThatThrownBy(() -> reservationService.findById(created.id()))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 이미_지난_예약이면_삭제할_수_없습니다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            LocalDate pastDate = TODAY.minusDays(1);

            ReservationRow saved = reservationDao.create(
                    new ReservationRow("유저1", pastDate, time, theme, store));

            assertThatThrownBy(() -> reservationService.delete(saved.id()))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 삭제하려는_id가_존재하지_않으면_예외() {
            assertThatThrownBy(() -> reservationService.delete(NOT_EXISTS_ID))
                    .isInstanceOf(RestApiException.class);
        }
    }

    @Nested
    @DisplayName("예약을 이름으로 삭제할 때: ")
    class DeleteByIdAndName {

        @Test
        void 정상_요청이면_삭제된다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            reservationService.delete(created.id(), "유저1");

            assertThatThrownBy(() -> reservationService.findById(created.id()))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 이미_지난_예약이면_삭제할_수_없습니다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            LocalDate pastDate = TODAY.minusDays(1);

            ReservationRow saved = reservationDao.create(
                    new ReservationRow("유저1", pastDate, time, theme, store));

            assertThatThrownBy(() -> reservationService.delete(saved.id(), "유저1"))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 삭제하려는_id가_존재하지_않으면_예외() {
            assertThatThrownBy(() -> reservationService.delete(NOT_EXISTS_ID, "유저1"))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 삭제하려는_name이_존재하지_않으면_예외() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.delete(created.id(), "없는유저"))
                    .isInstanceOf(RestApiException.class);
        }
    }

    @Nested
    @DisplayName("예약을 변경할 때: ")
    class Updated {

        @Test
        void 시간이_존재하지_않는다면_예외_처리한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.update(created.id(), created.name(),
                    updateOf(created.date(), NOT_EXISTS_ID, theme.id(), store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 테마가_존재하지_않는다면_예외_처리한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.update(created.id(), created.name(),
                    updateOf(created.date(), time.id(), NOT_EXISTS_ID, store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 예약이_존재하지_않는다면_예외_처리한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            ReservationResponseDto created = reservationService.create("유저1",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.update(NOT_EXISTS_ID, created.name(),
                    updateOf(created.date(), time.id(), theme.id(), store.id())))
                    .isInstanceOf(RestApiException.class);
        }

        @Test
        void 다른_예약과_슬롯이_겹치면_예외를_반환한다() {
            TimeRow time = givenTime(14);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = givenStore("강남점");
            reservationService.create("다른사람", requestOf(TODAY.plusDays(1), time.id(), theme.id(), store.id()));
            ReservationResponseDto mine = reservationService.create("나",
                    requestOf(TODAY, time.id(), theme.id(), store.id()));

            assertThatThrownBy(() -> reservationService.update(mine.id(), "나",
                    updateOf(TODAY.plusDays(1), time.id(), theme.id(), store.id())))
                    .isInstanceOf(RestApiException.class);
        }
    }
}
