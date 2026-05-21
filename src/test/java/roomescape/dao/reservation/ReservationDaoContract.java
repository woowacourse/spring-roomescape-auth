package roomescape.dao.reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import roomescape.dao.ReservationDao;
import roomescape.dao.StoreDao;
import roomescape.dao.ThemeDao;
import roomescape.dao.TimeDao;
import roomescape.dao.row.ReservationRow;
import roomescape.dao.row.StoreRow;
import roomescape.dao.row.ThemeRow;
import roomescape.dao.row.TimeRow;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;

public abstract class ReservationDaoContract {

    private static final LocalDate DATE = LocalDate.of(2026, 5, 10);
    private static final Long NOT_EXISTS_ID = Long.MAX_VALUE;

    @BeforeEach
    void cleanUp() {
        clear();
    }

    void clear() {
        clearReservation();
        clearStore();
        clearMember();
        clearTheme();
        clearTime();
    }

    abstract void clearTime();
    abstract void clearTheme();
    abstract void clearReservation();
    abstract void clearStore();
    abstract void clearMember();

    abstract ReservationDao reservationDao();
    abstract TimeDao timeDao();
    abstract ThemeDao themeDao();
    abstract StoreDao storeDao();
    abstract StoreRow savedStore();

    private TimeRow givenTime(int hour) {
        return timeDao().create(new TimeRow(LocalTime.of(hour, 0)));
    }

    private ThemeRow givenTheme(String name) {
        return themeDao().create(new ThemeRow(name, "url", "desc"));
    }

    private ReservationRow row(String name, LocalDate date, TimeRow time, ThemeRow theme, StoreRow store) {
        return new ReservationRow(name, date, time, theme, store);
    }

    @Nested
    @DisplayName("create는")
    class Create {

        @Test
        void 저장_후_ID가_채워진_객체를_반환한다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();

            ReservationRow saved = reservationDao().create(row("유저", DATE, time, theme, store));

            assertThat(saved.id()).isNotNull();
            assertThat(saved.name()).isEqualTo("유저");
        }

        @Test
        void 같은_theme_time_store_date_조합이면_DuplicateKeyException() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("유저1", DATE, time, theme, store));

            assertThatThrownBy(() ->
                    reservationDao().create(row("유저2", DATE, time, theme, store)))
                    .isInstanceOf(DuplicateKeyException.class);
        }

        @Test
        void 같은_theme_time_date이지만_store가_다르면_저장된다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store1 = savedStore();
            StoreRow store2 = savedStore();
            reservationDao().create(row("유저1", DATE, time, theme, store1));

            assertThatCode(() ->
                    reservationDao().create(row("유저2", DATE, time, theme, store2)))
                    .doesNotThrowAnyException();
        }

        @Test
        void 같은_theme_time이지만_date가_다르면_저장된다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("유저1", DATE, time, theme, store));

            assertThatCode(() ->
                    reservationDao().create(row("유저2", DATE.plusDays(1), time, theme, store)))
                    .doesNotThrowAnyException();
        }

        @Test
        void 같은_theme_date이지만_time이_다르면_저장된다() {
            TimeRow time1 = givenTime(10);
            TimeRow time2 = givenTime(12);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("유저1", DATE, time1, theme, store));

            assertThatCode(() ->
                    reservationDao().create(row("유저2", DATE, time2, theme, store)))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("findById는")
    class FindById {

        @Test
        void 존재하면_Optional로_감싸_반환한다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("달수", DATE, time, theme, store));

            Optional<ReservationRow> found = reservationDao().findById(saved.id());

            assertThat(found).isPresent().get().isEqualTo(saved);
        }

        @Test
        void 존재하지_않으면_Optional_empty() {
            assertThat(reservationDao().findById(NOT_EXISTS_ID)).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll은")
    class FindAll {

        @Test
        void 비어있으면_빈_리스트() {
            assertThat(reservationDao().findAll()).isEmpty();
        }

        @Test
        void 저장된_모든_예약을_반환한다() {
            TimeRow time1 = givenTime(10);
            TimeRow time2 = givenTime(12);
            ThemeRow theme1 = givenTheme("테마1");
            ThemeRow theme2 = givenTheme("테마2");
            StoreRow store = savedStore();

            ReservationRow first = reservationDao().create(row("유저1", DATE, time1, theme1, store));
            ReservationRow second = reservationDao().create(row("유저2", DATE, time2, theme2, store));

            List<ReservationRow> all = reservationDao().findAll();

            assertThat(all).hasSize(2).contains(first, second);
        }
    }

    @Nested
    @DisplayName("delete는")
    class Delete {

        @Test
        void 존재하는_ID는_1를_반환하고_삭제한다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("달수", DATE, time, theme, store));

            int affected = reservationDao().delete(saved.id());

            assertThat(affected).isEqualTo(1);
            assertThat(reservationDao().findById(saved.id())).isEmpty();
        }

        @Test
        void 존재하지_않는_ID는_0을_반환한다() {
            assertThat(reservationDao().delete(NOT_EXISTS_ID)).isZero();
        }

        @Test
        void 삭제_후_같은_조합으로_재예약_가능() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("유저1", DATE, time, theme, store));
            reservationDao().delete(saved.id());

            assertThatCode(() ->
                    reservationDao().create(row("유저2", DATE, time, theme, store)))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("findByIdAndName는")
    class FindByIdAndName {

        @Test
        void 존재하면_Optional로_감싸_반환한다() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("달수", DATE, time, theme, store));

            Optional<ReservationRow> found = reservationDao().findByIdAndName(saved.id(), saved.name());

            assertThat(found).isPresent().get().isEqualTo(saved);
        }

        @Test
        void 존재하지_않으면_Optional_empty() {
            assertThat(reservationDao().findByIdAndName(NOT_EXISTS_ID, "없는이름")).isEmpty();
        }
    }

    @Nested
    @DisplayName("existsBy는")
    class ExistsBy {

        @Test
        void existsById_저장된_ID는_true() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsById(saved.id())).isTrue();
        }

        @Test
        void existsById_없는_ID는_false() {
            assertThat(reservationDao().existsById(NOT_EXISTS_ID)).isFalse();
        }

        @Test
        void existsByThemeIdAndTimeIdAndStoreIdAndDate_일치하면_true() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsByThemeIdAndTimeIdAndStoreIdAndDate(
                    theme.id(), time.id(), store.id(), DATE)).isTrue();
        }

        @Test
        void existsByThemeIdAndTimeIdAndStoreIdAndDate_date만_달라도_false() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsByThemeIdAndTimeIdAndStoreIdAndDate(
                    theme.id(), time.id(), store.id(), DATE.plusDays(1))).isFalse();
        }

        @Test
        void existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot_자기_자신만_있으면_false() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            ReservationRow saved = reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(
                    theme.id(), time.id(), store.id(), DATE, saved.id())).isFalse();
        }

        @Test
        void existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot_같은_슬롯에_다른_예약이_있으면_true() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("달수", DATE, time, theme, store));
            StoreRow store2 = savedStore();
            ReservationRow me = reservationDao().create(row("철수", DATE, time, theme, store2));

            assertThat(reservationDao().existsByThemeIdAndTimeIdAndStoreIdAndDateAndIdNot(
                    theme.id(), time.id(), store.id(), DATE, me.id())).isTrue();
        }

        @Test
        void existsByThemeId_예약이_있으면_true() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsByThemeId(theme.id())).isTrue();
        }

        @Test
        void existsByThemeId_예약이_없으면_false() {
            assertThat(reservationDao().existsByThemeId(NOT_EXISTS_ID)).isFalse();
        }

        @Test
        void existsByTimeId_예약이_있으면_true() {
            TimeRow time = givenTime(10);
            ThemeRow theme = givenTheme("방탈출");
            StoreRow store = savedStore();
            reservationDao().create(row("달수", DATE, time, theme, store));

            assertThat(reservationDao().existsByTimeId(time.id())).isTrue();
        }

        @Test
        void existsByTimeId_예약이_없으면_false() {
            assertThat(reservationDao().existsByTimeId(NOT_EXISTS_ID)).isFalse();
        }
    }
}
