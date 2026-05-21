package roomescape.reservation.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.reservation.domain.Reservation;
import roomescape.store.domain.Store;
import roomescape.theme.domain.Theme;
import roomescape.time.domain.ReservationTime;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(ReservationRepository.class)
class ReservationRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ReservationRepository reservationRepository;

    private ReservationTime time;
    private Theme theme;
    private Member member;
    private Store store;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM reservation");
        jdbcTemplate.update("DELETE FROM reservation_time");
        jdbcTemplate.update("DELETE FROM theme");
        jdbcTemplate.update("DELETE FROM member");
        jdbcTemplate.update("DELETE FROM store");

        jdbcTemplate.update("INSERT INTO store (name) VALUES (?)", "강남점");
        Long storeId = jdbcTemplate.queryForObject(
                "SELECT id FROM store WHERE name = ?", Long.class, "강남점");
        this.store = new Store(storeId, "강남점");

        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "10:00");
        jdbcTemplate.update("INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?, ?, ?, ?)",
                "공포방", "무서운방입니다.", "image-url", storeId);
        jdbcTemplate.update("INSERT INTO member (email, password, name, role, store_id) VALUES (?, ?, ?, ?, ?)",
                "test@test.com", "1234", "어셔", "NORMAL", null);
        this.time = jdbcTemplate.queryForObject("SELECT * FROM reservation_time",
                (rs, rowNum) -> new ReservationTime(
                        rs.getLong("id"),
                        LocalTime.parse(rs.getString("start_at"))));
        this.theme = jdbcTemplate.queryForObject("SELECT * FROM theme",
                (rs, rowNum) -> new Theme(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("thumbnail"),
                        store));
        this.member = jdbcTemplate.queryForObject("SELECT * FROM member",
                (rs, rowNum) -> new Member(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        Role.valueOf(rs.getString("role")),
                        rs.getObject("store_id", Long.class)));
    }

    @Test
    void 예약을_저장한다() {
        Reservation saved = reservationRepository.save(new Reservation(null, member, LocalDate.of(2026, 5, 10), time, theme));

        assertThat(saved.getId()).isPositive();
    }

    @Test
    void 예약_전체_조회시_예약_시간_테마를_함께_반환한다() {
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        List<Reservation> result = reservationRepository.findAll();

        assertThat(result).hasSize(1);
        Reservation reservation = result.get(0);
        assertThat(reservation.getMember().getId()).isEqualTo(member.getId());
        assertThat(reservation.getDate()).isEqualTo(LocalDate.of(2026, 5, 10));
        assertThat(reservation.getTime().getId()).isEqualTo(time.getId());
        assertThat(reservation.getTime().getStartAt()).isEqualTo(LocalTime.of(10, 0));
        assertThat(reservation.getTheme().getId()).isEqualTo(theme.getId());
        assertThat(reservation.getTheme().getName()).isEqualTo("공포방");
        assertThat(reservation.getTheme().getDescription()).isEqualTo("무서운방입니다.");
        assertThat(reservation.getTheme().getThumbnail()).isEqualTo("image-url");
        assertThat(reservation.getTheme().getStoreId()).isEqualTo(store.getId());
    }

    @Test
    void 예약을_삭제하면_삭제된_행_수가_반환되고_DB에서_삭제된다() {
        Reservation savedReservation = reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        int deletedRows = reservationRepository.deleteById(savedReservation.getId());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM reservation WHERE id = ?", Integer.class, savedReservation.getId());
        assertThat(deletedRows).isEqualTo(1);
        assertThat(count).isZero();
    }

    @Test
    void 동일한테마_동일한시간대에_예약이_존재한다면_true를_반환한다() {
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        boolean result = reservationRepository.existsByDateAndTimeIdAndThemeId(LocalDate.of(2026, 5, 10), time.getId(), theme.getId());

        assertThat(result).isTrue();
    }

    @Test
    void 동일한테마_동일한시간대에_예약이_존재하지_않으면_false를_반환한다() {
        boolean result = reservationRepository.existsByDateAndTimeIdAndThemeId(LocalDate.of(2026, 5, 10), time.getId(), theme.getId());

        assertThat(result).isFalse();
    }

    @Test
    void 해당_시간에_예약이_존재하면_true를_반환한다() {
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        boolean result = reservationRepository.existsByTimeId(time.getId());

        assertThat(result).isTrue();
    }

    @Test
    void 해당_시간에_예약이_존재하지_않다면_false를_반환한다() {
        boolean result = reservationRepository.existsByTimeId(time.getId());

        assertThat(result).isFalse();
    }

    @Test
    void 해당_테마에_예약이_존재하면_true를_반환한다() {
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        boolean result = reservationRepository.existsByThemeId(theme.getId());

        assertThat(result).isTrue();
    }

    @Test
    void 해당_테마에_예약이_존재하지_않다면_false를_반환한다() {
        boolean result = reservationRepository.existsByThemeId(theme.getId());

        assertThat(result).isFalse();
    }

    @Test
    void 사용자_이름으로_등록된_예약이_존재한다면_이름과_동일한_예약들을_반환한다() {
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 11), time, theme));

        List<Reservation> result = reservationRepository.findByMemberId(member.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(r
                -> r.getMember().getId().equals(member.getId()));
    }

    @Test
    void 동일한_사용자_이름으로_등록된_예약이_존재하지_않는다면_빈값을_반환한다() {
        List<Reservation> result = reservationRepository.findByMemberId(member.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void 예약_id로_데이터존재여부_조회시_등록된_예약이_존재한다면_true를_반환한다() {
        Reservation reservation = reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));

        boolean result = reservationRepository.existsById(reservation.getId());

        assertThat(result).isTrue();
    }

    @Test
    void 예약_id로_데이터존재여부_조회시_예약이_존재하지_않다면_false를_반환한다() {
        boolean result = reservationRepository.existsById(1L);

        assertThat(result).isFalse();
    }

    @Test
    void 예약id에_해당하는_예약의_date와_time_id를_변경한다() {
        Reservation saved = reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 20), time, theme));

        jdbcTemplate.update("INSERT INTO reservation_time (start_at) VALUES (?)", "15:00");

        ReservationTime newTime = jdbcTemplate.queryForObject(
                "SELECT * FROM reservation_time WHERE start_at = '15:00'",
                (rs, rowNum) -> new ReservationTime(
                        rs.getLong("id"),
                        LocalTime.parse(rs.getString("start_at"))));

        int updated = reservationRepository.update(
                saved.getId(), LocalDate.of(2026, 5, 25), newTime.getId());

        assertThat(updated).isEqualTo(1);
        Reservation updatedReservation = reservationRepository.findById(saved.getId()).orElseThrow();
        assertThat(updatedReservation.getDate()).isEqualTo(LocalDate.of(2026, 5, 25));
        assertThat(updatedReservation.getTime().getId()).isEqualTo(newTime.getId());
    }

    @Test
    void 매장_id로_조회하면_해당_매장의_예약만_반환한다() {
        // 강남점 예약 2건
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 10), time, theme));
        reservationRepository.save(new Reservation(
                null, member, LocalDate.of(2026, 5, 11), time, theme));

        // 홍대점 테마 + 예약 1건
        jdbcTemplate.update("INSERT INTO store (name) VALUES (?)", "홍대점");
        Long hongdaeId = jdbcTemplate.queryForObject(
                "SELECT id FROM store WHERE name = ?", Long.class, "홍대점");
        jdbcTemplate.update("INSERT INTO theme (name, description, thumbnail, store_id) VALUES (?, ?, ?, ?)",
                "홍대공포", "무서움", "thumb.png", hongdaeId);
        Long hongdaeThemeId = jdbcTemplate.queryForObject(
                "SELECT id FROM theme WHERE store_id = ?", Long.class, hongdaeId);
        jdbcTemplate.update("INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (?, ?, ?, ?)",
                member.getId(), "2026-05-12", time.getId(), hongdaeThemeId);

        List<Reservation> gangnamReservations = reservationRepository.findByManagerStoreId(store.getId());
        List<Reservation> hongdaeReservations = reservationRepository.findByManagerStoreId(hongdaeId);

        assertThat(gangnamReservations).hasSize(2);
        assertThat(hongdaeReservations).hasSize(1);
    }
}
